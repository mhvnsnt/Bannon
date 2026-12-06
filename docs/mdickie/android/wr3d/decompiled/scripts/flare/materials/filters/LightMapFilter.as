package flare.materials.filters
{
   import flare.core.*;
   import flare.flsl.*;
   import flash.events.*;
   import flash.utils.*;
   
   public class LightMapFilter extends FLSLFilter
   {
      
      private static var flsl:Class = LightMapFilter_flsl;
      
      private static var data:ByteArray = new flsl();
      
      public function LightMapFilter(texture:Texture3D = null)
      {
         super(null,"");
         if(texture)
         {
            texture.wrapMode = Texture3D.WRAP_CLAMP;
            texture.mipMode = Texture3D.MIP_NONE;
         }
         this.byteCode = data;
         this.params.texture.value = texture;
      }
   }
}

