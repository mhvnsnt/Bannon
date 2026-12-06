package flare.materials.filters
{
   import flare.flsl.FLSLFilter;
   import flash.utils.ByteArray;
   
   public class VertexColorFilter extends FLSLFilter
   {
      
      private static var flsl:Class = VertexColorFilter_flsl;
      
      private static var data:ByteArray = new flsl();
      
      public function VertexColorFilter(channel:int = 0, blendMode:String = "multiply")
      {
         super(data,blendMode);
      }
   }
}

