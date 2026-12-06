package flare.materials.filters
{
   import flare.flsl.FLSLFilter;
   import flash.utils.ByteArray;
   
   public class FlipNormalsFilter extends FLSLFilter
   {
      
      private static var flsl:Class = FlipNormalsFilter_flsl;
      
      private static var data:ByteArray = new flsl();
      
      public function FlipNormalsFilter()
      {
         super(data,"");
      }
   }
}

