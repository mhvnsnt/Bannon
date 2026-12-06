package flare.core
{
   import flare.utils.*;
   import flash.geom.*;
   
   public class Spline3D
   {
      
      private static var _dir:Vector3D = new Vector3D();
      
      private static var _pos:Vector3D = new Vector3D();
      
      public var knots:Vector.<Knot3D> = new Vector.<Knot3D>();
      
      private var _closed:Boolean = false;
      
      private var _count:int;
      
      public function Spline3D()
      {
         super();
      }
      
      public function toString() : String
      {
         return "[object Spline3D]";
      }
      
      public function clone() : Spline3D
      {
         var k:Knot3D = null;
         var n:Spline3D = new Spline3D();
         for each(k in this.knots)
         {
            n.knots.push(k.clone() as Knot3D);
         }
         n.closed = this.closed;
         return n;
      }
      
      public function getPoint(value:Number, out:Vector3D = null) : Vector3D
      {
         if(value < 0)
         {
            value = 0;
         }
         else if(value > 1)
         {
            value = 1;
         }
         out ||= new Vector3D();
         var ratio:Number = 1 / this._count;
         var index:Number = Math.floor(value / ratio);
         var k0:Knot3D = this.knots[index];
         var k1:Knot3D = index + 1 < this.knots.length ? this.knots[index + 1] : this.knots[0];
         this.getSegmentPoint(k0,k1,value / ratio - index,out);
         return out;
      }
      
      private function getSegmentPoint(k0:Knot3D, k1:Knot3D, value:Number, out:Vector3D = null) : void
      {
         var a:Number = NaN;
         var b:Number = NaN;
         var c:Number = NaN;
         var d:Number = NaN;
         var e:Number = NaN;
         d = value * value;
         a = 1 - value;
         e = a * a;
         b = e * a;
         c = d * value;
         out.x = b * k0.x + 3 * value * e * k0.outVec.x + 3 * d * a * k1.inVec.x + c * k1.x;
         out.y = b * k0.y + 3 * value * e * k0.outVec.y + 3 * d * a * k1.inVec.y + c * k1.y;
         out.z = b * k0.z + 3 * value * e * k0.outVec.z + 3 * d * a * k1.inVec.z + c * k1.z;
      }
      
      public function getTangent(value:Number, out:Vector3D = null) : Vector3D
      {
         if(value < 0)
         {
            value = 0;
         }
         else if(value > 1)
         {
            value = 1;
         }
         out ||= new Vector3D();
         var ratio:Number = 1 / this._count;
         var index:Number = Math.floor(value / ratio);
         var k0:Knot3D = this.knots[index];
         var k1:Knot3D = index + 1 < this.knots.length ? this.knots[index + 1] : this.knots[0];
         this.getSetgmentTangent(k0,k1,value / ratio - index,out);
         return out;
      }
      
      private function getSetgmentTangent(k0:Knot3D, k1:Knot3D, value:Number, out:Vector3D) : void
      {
         if(value < 0)
         {
            value = 0;
         }
         else if(value > 1)
         {
            value = 1;
         }
         this.getSegmentPoint(k0,k1,value,_pos);
         this.getSegmentPoint(k0,k1,value - 0.001,_dir);
         Vector3DUtils.sub(_pos,_dir,out);
         out.normalize();
      }
      
      public function get closed() : Boolean
      {
         return this._closed;
      }
      
      public function set closed(value:Boolean) : void
      {
         this._closed = value;
         if(value)
         {
            this._count = this.knots.length;
         }
         else
         {
            this._count = this.knots.length - 1;
         }
      }
   }
}

