package flare.materials
{
   import flare.core.*;
   import flare.flsl.*;
   import flash.utils.*;
   
   public class QuadMaterial extends FLSLMaterial
   {
      
      private static var flsl:Class = QuadMaterial_flsl;
      
      private static var data:ByteArray = new flsl();
      
      private var _texture:Texture3D;
      
      public function QuadMaterial(texture:Texture3D = null)
      {
         super("quad");
         this.byteCode = data;
         this.texture = texture;
         this.rebuild();
      }
      
      public function get texture() : Texture3D
      {
         return this._texture;
      }
      
      public function set texture(value:Texture3D) : void
      {
         this._texture = value;
         this.params.texture.value = this._texture;
      }
   }
}

