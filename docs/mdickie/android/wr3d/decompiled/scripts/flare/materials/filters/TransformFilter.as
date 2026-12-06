package flare.materials.filters
{
   import flare.flsl.FLSLFilter;
   import flare.flsl.FLSLShader;
   import flash.display.BlendMode;
   
   public class TransformFilter extends FLSLFilter
   {
      
      public function TransformFilter()
      {
         super(null,BlendMode.MULTIPLY,"flare.transforms.transform");
      }
      
      override public function process(scope:FLSLShader) : void
      {
         scope.outputVertex = scope.call(techniqueName);
      }
   }
}

