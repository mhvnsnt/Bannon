package flare.collisions
{
   import flare.core.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.geom.*;
   import flash.utils.*;
   
   public class MouseCollision
   {
      
      private static var _pos:Vector3D = new Vector3D();
      
      private static var _dir:Vector3D = new Vector3D();
      
      private static var _inv:Matrix3D = new Matrix3D();
      
      private static var _raw:Vector.<Number> = new Vector.<Number>(16,true);
      
      public var data:Vector.<CollisionInfo> = new Vector.<CollisionInfo>();
      
      private var _ray:RayCollision;
      
      private var _cam:Camera3D;
      
      public function MouseCollision(camera:Camera3D = null)
      {
         super();
         this._cam = camera;
         this._ray = new RayCollision();
      }
      
      public function dispose() : void
      {
         this.data = null;
         this._cam = null;
         this._ray.dispose();
         this._ray = null;
      }
      
      public function test(x:Number, y:Number, getAllPolysUnderPoint:Boolean = false, ignoreInvisible:Boolean = true, ignoreBackFace:Boolean = true) : Boolean
      {
         if(!this.getCameraDir(x,y))
         {
            return false;
         }
         this._ray.ignoreMouseDissabled = true;
         this._ray.test(_pos,_dir,getAllPolysUnderPoint,ignoreInvisible,ignoreBackFace);
         this.data = this._ray.data;
         return this._ray.collided;
      }
      
      private function getCameraDir(x:Number, y:Number) : Boolean
      {
         var camera:Camera3D = this._cam ? this._cam : Device3D.camera;
         var viewport:Rectangle = Device3D.scene.viewPort;
         if(!camera || !viewport)
         {
            return false;
         }
         camera.getPointDir(x,y,_dir,_pos);
         return true;
      }
      
      public function addCollisionWith(pivot:Pivot3D, includeChildren:Boolean = true) : void
      {
         this._ray.addCollisionWith(pivot,includeChildren);
      }
      
      public function removeCollisionWith(pivot:Pivot3D, includeChildren:Boolean = true) : void
      {
         this._ray.removeCollisionWith(pivot,includeChildren);
      }
      
      public function get camera() : Camera3D
      {
         return this._cam;
      }
      
      public function set camera(value:Camera3D) : void
      {
         this._cam = value;
      }
      
      public function get collisionTime() : int
      {
         return this._ray.collisionTime;
      }
      
      public function get collisionCount() : int
      {
         return this._ray.collisionCount;
      }
      
      public function get collided() : Boolean
      {
         return this._ray.collided;
      }
      
      public function get ray() : RayCollision
      {
         return this._ray;
      }
   }
}

