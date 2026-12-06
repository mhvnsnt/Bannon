package flare.materials.filters
{
   import flare.flsl.*;
   import flash.display.*;
   import flash.utils.*;
   
   public class FogFilter extends FLSLFilter
   {
      
      private static var flsl:Class = FogFilter_flsl;
      
      private static var data:ByteArray = new flsl();
      
      public function FogFilter(near:Number = 0, far:Number = 1000, blendMode:String = "multiply")
      {
         super(data,blendMode);
         params.nearFar.value = Vector.<Number>([near,far]);
      }
   }
}

