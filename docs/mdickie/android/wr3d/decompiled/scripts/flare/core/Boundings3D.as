package flare.core
{
   import flash.geom.Vector3D;
   
   public class Boundings3D
   {
      
      public var radius:Number = 0;
      
      public var min:Vector3D;
      
      public var max:Vector3D;
      
      public var length:Vector3D;
      
      public var center:Vector3D;
      
      public function Boundings3D()
      {
         super();
         this.reset();
      }
      
      public function clone() : Boundings3D
      {
         var b:Boundings3D = new Boundings3D();
         b.radius = this.radius;
         b.min = this.min.clone();
         b.max = this.max.clone();
         b.length = this.length.clone();
         b.center = this.center.clone();
         return b;
      }
      
      public function toString() : String
      {
         return "[object Boundings3D]";
      }
      
      public function reset() : void
      {
         this.radius = 0;
         this.min = new Vector3D();
         this.max = new Vector3D();
         this.center = new Vector3D();
         this.length = new Vector3D();
      }
   }
}

