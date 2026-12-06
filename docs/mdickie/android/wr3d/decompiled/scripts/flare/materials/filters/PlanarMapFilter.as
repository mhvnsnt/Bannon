package flare.materials.filters
{
   import flare.core.*;
   import flare.flsl.*;
   import flash.display.*;
   import flash.utils.*;
   
   public class PlanarMapFilter extends FLSLFilter
   {
      
      private static var flsl:Class = PlanarMapFilter_flsl;
      
      private static var data:ByteArray = new flsl();
      
      public static const PROJECTED:String = "projected";
      
      public static const SPHERICAL:String = "spherical";
      
      public function PlanarMapFilter(texture:Texture3D = null, blendMode:String = "multiply", techniqueName:String = "projected")
      {
         super(data,blendMode,techniqueName);
         params.texture.value = texture;
      }
   }
}

