package dk.mattidk.amd;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;

/** Only foliage and isolated trunks are safe to remove from the collision pass. */
public final class CameraSpace {
    public static boolean soft(BlockView world, BlockPos pos, BlockState block) {
        if(block.isIn(BlockTags.LEAVES))return true;
        if(Options.DECOR.on() && (block.getBlock() instanceof net.minecraft.block.LanternBlock
                || block.isOf(net.minecraft.block.Blocks.CHAIN)))return true;
        if(!block.isIn(BlockTags.LOGS))return false;
        for(var dir:Direction.Type.HORIZONTAL){
            var adjacent=pos.offset(dir);
            if(world.getBlockState(adjacent).isOpaqueFullCube(world,adjacent))return false;
        }
        for(int i=1;i<=12;i++){
            var above=world.getBlockState(pos.up(i));
            if(above.isIn(BlockTags.LEAVES))return true;
            if(!above.isIn(BlockTags.LOGS))break;
        }
        return false;
    }

    public static float clip(Camera camera,float desired){
        var c=MinecraftClient.getInstance();
        var origin=camera.getPos();
        var forward=camera.getHorizontalPlane();
        var travel=new Vec3d(-forward.x,-forward.y,-forward.z).multiply(desired);
        float limit=desired;
        // Test the centre as well as the eight corners of a box around the near plane.
        for(int i=0;i<9;i++){
            var start=i==8?origin:origin.add((i&1)==0?-.12:.12,(i&2)==0?-.12:.12,(i&4)==0?-.12:.12);
            var hit=c.world.raycast(new RaycastContext(start,start.add(travel),RaycastContext.ShapeType.VISUAL,
                    RaycastContext.FluidHandling.NONE,c.player){
                @Override public VoxelShape getBlockShape(BlockState state,BlockView view,BlockPos pos){
                    if(soft(view,pos,state))return VoxelShapes.empty();
                    if(state.isOpaqueFullCube(view,pos))return VoxelShapes.fullCube();
                    return super.getBlockShape(state,view,pos);
                }
            });
            if(hit.getType()==HitResult.Type.BLOCK)
                limit=Math.min(limit,Math.max(0,(float)start.distanceTo(hit.getPos())-.045f));
        }
        return limit;
    }
}
