package flare.materials.filters
{
   import flare.flsl.*;
   import flash.utils.*;
   
   public class SelfColorFilter extends FLSLFilter
   {
      
      private static var flsl:Class = SelfColorFilter_flsl;
      
      private static var data:ByteArray = new flsl();
      
      private var _color:Vector.<Number> = new Vector.<Number>(4);
      
      private var _level:Number;
      
      public function SelfColorFilter(color:int = 0, level:Number = 1)
      {
         super(data,"");
         this._level = level;
         params.selfColor.value = this._color;
         this.color = color;
      }
      
      public function set color(value:uint) : void
      {
         var a:Number = (uint(value >> 24) & 0xFF) / 255;
         var r:Number = (uint(value >> 16) & 0xFF) / 255;
         var g:Number = (uint(value >> 8) & 0xFF) / 255;
         var b:Number = (uint(value >> 0) & 0xFF) / 255;
         this._color[0] = r;
         this._color[1] = g;
         this._color[2] = b;
         this._color[3] = 1 * this._level;
      }
      
      public function get color() : uint
      {
         return this._color[3] * 255 << 24 ^ this._color[0] * 255 << 16 ^ this._color[1] * 255 << 8 ^ this._color[2] * 255;
      }
      
      public function get level() : Number
      {
         return this._level;
      }
      
      public function set level(value:Number) : void
      {
         this._level = value;
         this.color = this.color;
      }
   }
}

