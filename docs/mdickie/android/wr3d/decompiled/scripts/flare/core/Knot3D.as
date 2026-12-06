package flare.core
{
   import flash.geom.Vector3D;
   
   public class Knot3D extends Vector3D
   {
      
      public var inVec:Vector3D = new Vector3D();
      
      public var outVec:Vector3D = new Vector3D();
      
      public function Knot3D()
      {
         super();
      }
      
      override public function toString() : String
      {
         return "[object Knot3D]";
      }
      
      override public function clone() : Vector3D
      {
         var n:Knot3D = new Knot3D();
         n.x = x;
         n.y = y;
         n.z = z;
         n.w = w;
         n.inVec = this.inVec.clone();
         n.outVec = this.outVec.clone();
         return n;
      }
   }
}

