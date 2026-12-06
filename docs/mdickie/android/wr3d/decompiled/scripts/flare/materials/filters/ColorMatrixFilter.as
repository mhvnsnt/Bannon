package flare.materials.filters
{
   import flare.flsl.*;
   import flash.utils.*;
   
   public class ColorMatrixFilter extends FLSLFilter
   {
      
      private static var flsl:Class = ColorMatrixFilter_flsl;
      
      private static var data:ByteArray = new flsl();
      
      public static const GRAY:Vector.<Number> = Vector.<Number>([0.212671,0.71516,0.072169,0,0.212671,0.71516,0.072169,0,0.212671,0.71516,0.072169,0,0,0,0,1]);
      
      private var _values:Vector.<Number>;
      
      public function ColorMatrixFilter(values:Vector.<Number> = null)
      {
         super(data,null);
         techniqueName = "colorMatrix";
         if(!values)
         {
            values = Vector.<Number>([1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1]);
         }
         params.matrix.value = values;
      }
      
      public function get values() : Vector.<Number>
      {
         return params.matrix.value;
      }
      
      public function set values(value:Vector.<Number>) : void
      {
         params.matrix.value = value;
      }
   }
}

