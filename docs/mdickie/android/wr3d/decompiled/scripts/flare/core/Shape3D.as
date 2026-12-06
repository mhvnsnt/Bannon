package flare.core
{
   import flare.utils.*;
   import flash.geom.*;
   
   public class Shape3D extends Pivot3D
   {
      
      public var splines:Vector.<Spline3D> = new Vector.<Spline3D>();
      
      public var color:uint = 16777215;
      
      private var _bounds:Boundings3D;
      
      public function Shape3D(name:String = "")
      {
         super(name);
      }
      
      override public function toString() : String
      {
         return "[object Shape3D]";
      }
      
      override public function clone() : Pivot3D
      {
         var c:Pivot3D = null;
         var n:Shape3D = new Shape3D(name);
         n.copyFrom(this);
         n.color = this.color;
         n.splines = this.splines.concat();
         for each(c in children)
         {
            n.addChild(c.clone());
         }
         return n;
      }
      
      public function getPoint(value:Number, global:Boolean = true, out:Vector3D = null) : Vector3D
      {
         out ||= new Vector3D();
         var index:int = value * this.splines.length;
         var delta:Number = 1 / this.splines.length;
         var offset:Number = value - index * delta;
         this.splines[index].getPoint(offset / delta,out);
         if(global)
         {
            localToGlobal(out,out);
         }
         return out;
      }
      
      public function getTangent(value:Number, global:Boolean = true, out:Vector3D = null) : Vector3D
      {
         out ||= new Vector3D();
         var index:int = value * this.splines.length;
         var delta:Number = 1 / this.splines.length;
         var offset:Number = value - index * delta;
         this.splines[index].getTangent(offset / delta,out);
         if(global)
         {
            localToGlobalVector(out,out);
         }
         return out;
      }
      
      public function updateBoundings() : void
      {
         this._bounds = null;
         this._bounds = this.bounds;
      }
      
      public function get bounds() : Boundings3D
      {
         var s:Spline3D = null;
         var dx:Number = NaN;
         var dy:Number = NaN;
         var dz:Number = NaN;
         var temp:Number = NaN;
         var len:int = 0;
         var i:int = 0;
         if(this._bounds)
         {
            return this._bounds;
         }
         this._bounds = new Boundings3D();
         this.bounds.min.setTo(10000000,10000000,10000000);
         this.bounds.max.setTo(-10000000,-10000000,-10000000);
         var v:Vector3D = new Vector3D();
         for each(s in this.splines)
         {
            len = int(s.knots.length);
            for(i = 0; i < 40; i++)
            {
               if(len < 2)
               {
                  if(len == 1)
                  {
                     v.copyFrom(s.knots[0]);
                  }
                  else
                  {
                     v.setTo(0,0,0);
                  }
                  i = 40;
               }
               else
               {
                  v = s.getPoint(i / 40,v);
               }
               if(v.x < this._bounds.min.x)
               {
                  this._bounds.min.x = v.x;
               }
               if(v.y < this._bounds.min.y)
               {
                  this._bounds.min.y = v.y;
               }
               if(v.z < this._bounds.min.z)
               {
                  this._bounds.min.z = v.z;
               }
               if(v.x > this._bounds.max.x)
               {
                  this._bounds.max.x = v.x;
               }
               if(v.y > this._bounds.max.y)
               {
                  this._bounds.max.y = v.y;
               }
               if(v.z > this._bounds.max.z)
               {
                  this._bounds.max.z = v.z;
               }
            }
         }
         this._bounds.length.x = this._bounds.max.x - this._bounds.min.x;
         this._bounds.length.y = this._bounds.max.y - this._bounds.min.y;
         this._bounds.length.z = this._bounds.max.z - this._bounds.min.z;
         this._bounds.center.x = this._bounds.length.x * 0.5 + this._bounds.min.x;
         this._bounds.center.y = this._bounds.length.y * 0.5 + this._bounds.min.y;
         this._bounds.center.z = this._bounds.length.z * 0.5 + this._bounds.min.z;
         for each(s in this.splines)
         {
            for each(v in s.knots)
            {
               dx = this._bounds.center.x - v.x;
               dy = this._bounds.center.y - v.y;
               dz = this._bounds.center.z - v.z;
               temp = dx * dx + dy * dy + dz * dz;
               if(temp > this._bounds.radius)
               {
                  this._bounds.radius = temp;
               }
            }
         }
         this._bounds.radius = Math.sqrt(this._bounds.radius);
         return this._bounds;
      }
      
      public function set bounds(value:Boundings3D) : void
      {
         this._bounds = value;
      }
   }
}

