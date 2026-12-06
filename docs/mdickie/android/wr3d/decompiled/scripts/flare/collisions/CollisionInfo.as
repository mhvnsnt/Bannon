package flare.collisions
{
   import flare.core.Mesh3D;
   import flare.core.Poly3D;
   import flare.core.Surface3D;
   import flash.geom.Vector3D;
   
   public class CollisionInfo
   {
      
      public var mesh:Mesh3D;
      
      public var surface:Surface3D;
      
      public var poly:Poly3D;
      
      public var point:Vector3D = new Vector3D();
      
      public var normal:Vector3D = new Vector3D();
      
      public var u:Number;
      
      public var v:Number;
      
      public function CollisionInfo()
      {
         super();
      }
      
      public function toString() : String
      {
         return "[object CollisionInfo]";
      }
   }
}

