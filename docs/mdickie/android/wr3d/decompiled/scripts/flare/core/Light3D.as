package flare.core
{
   import flare.materials.*;
   import flare.materials.filters.*;
   import flare.primitives.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.display.*;
   import flash.geom.*;
   
   public class Light3D extends Pivot3D
   {
      
      private static const _position:Vector3D = new Vector3D();
      
      public static const DIRECTIONAL:int = 0;
      
      public static const POINT:int = 1;
      
      public var type:int;
      
      public var color:Vector3D = new Vector3D(1,1,1);
      
      public var radius:Number = 0;
      
      public var attenuation:Number = 100;
      
      public var infinite:Boolean = true;
      
      public var multiplier:Number = 1;
      
      public var sample:BitmapData = new BitmapData(LightFilter.lightSamples,LightFilter.lightSamplesRate,false,0);
      
      public function Light3D(name:String = "", type:int = 1)
      {
         this.type = type;
         this.setParams(16777215,100,1,1,true);
         super(name);
      }
      
      override public function dispose() : void
      {
         super.dispose();
         this.sample.dispose();
         this.sample = null;
      }
      
      override public function clone() : Pivot3D
      {
         var c:Pivot3D = null;
         var l:Light3D = new Light3D(name,this.type);
         l.copyFrom(this);
         l.setParams(this.color.x * 255 << 16 ^ this.color.y * 255 << 8 ^ this.color.z * 255,this.radius,this.attenuation,this.multiplier,this.infinite);
         for each(c in children)
         {
            if(!c.lock)
            {
               l.addChild(c.clone());
            }
         }
         return l;
      }
      
      override public function get inView() : Boolean
      {
         var min:Number = -1000000;
         var max:Number = 1000000;
         if(this.infinite || this.type == DIRECTIONAL)
         {
            priority = min;
            return true;
         }
         priority = max;
         world.copyColumnTo(3,_position);
         Matrix3DUtils.transformVector(Device3D.view,_position,_position);
         var zoom:Number = 1 / Device3D.camera.zoom / _position.z;
         var ratio:Number = Device3D.camera.aspectRatio;
         if(_position.length > this.radius)
         {
            if((_position.x + this.radius) * zoom < -1)
            {
               return false;
            }
            if((_position.x - this.radius) * zoom > 1)
            {
               return false;
            }
            if((_position.y + this.radius) * zoom * ratio < -1)
            {
               return false;
            }
            if((_position.y - this.radius) * zoom * ratio > 1)
            {
               return false;
            }
            if(_position.z - this.radius > Device3D.camera.far)
            {
               return false;
            }
            if(_position.z + this.radius < Device3D.camera.near)
            {
               return false;
            }
         }
         priority = _position.z / Device3D.camera.far * 100000;
         return true;
      }
      
      override public function draw(includeChildren:Boolean = true, material:Material3D = null) : void
      {
         var child:Pivot3D = null;
         if(_eventFlags & ENTER_DRAW_FLAG)
         {
            dispatchEvent(_enterDrawEvent);
         }
         if(includeChildren)
         {
            for each(child in children)
            {
               child.draw(true,material);
            }
         }
         if(this.inView)
         {
         }
         if(_eventFlags & EXIT_DRAW_FLAG)
         {
            dispatchEvent(_exitDrawEvent);
         }
      }
      
      public function setParams(color:int = 16777215, radius:Number = 0, attenuation:Number = 1, multiplier:Number = 1, infinite:Boolean = false) : void
      {
         if(this.type == DIRECTIONAL)
         {
            infinite = true;
         }
         this.radius = radius;
         this.attenuation = attenuation;
         this.color.x = (color & 0xFF0000) >> 16;
         this.color.y = (color & 0xFF00) >> 8;
         this.color.z = color & 0xFF;
         this.color.scaleBy(1 / 255);
         this.infinite = infinite;
         this.multiplier = multiplier;
         var colors:Array = [color,color,color,0];
         var ratios:Array = [];
         var r:Number = radius * radius;
         ratios.push(0,0);
         if(infinite)
         {
            ratios.push(255,255);
         }
         else
         {
            ratios.push((1 - attenuation) * (1 - attenuation) * radius * radius / r * 253);
            ratios.push(radius * radius / r * 253);
            if(ratios[2] >= ratios[3])
            {
               ratios[2] = ratios[3] - 1;
            }
         }
         this.setColors(this.sample,colors,null,ratios);
         var m:Number = multiplier / 5;
         this.sample.colorTransform(this.sample.rect,new ColorTransform(m,m,m));
      }
      
      private function setColors(bmp:BitmapData, colors:Array, alphas:Array = null, ratios:Array = null) : void
      {
         var shape:Shape = new Shape();
         var matrix:Matrix = new Matrix();
         matrix.createGradientBox(bmp.width,bmp.height);
         shape.graphics.beginGradientFill(GradientType.LINEAR,colors,alphas,ratios,matrix,SpreadMethod.PAD,InterpolationMethod.RGB);
         shape.graphics.drawRect(0,0,bmp.width,bmp.height);
         bmp.draw(shape);
      }
   }
}

