package flare.materials.filters
{
   import flare.core.*;
   import flare.flsl.*;
   import flare.materials.*;
   import flash.display.*;
   import flash.events.*;
   import flash.utils.*;
   
   public class TextureMapFilter extends FLSLFilter
   {
      
      private static var flsl:Class = TextureMapFilter_flsl;
      
      private static var data:ByteArray = new flsl();
      
      public function TextureMapFilter(texture:Texture3D = null, channel:int = 0, blendMode:String = "multiply", alpha:Number = 1)
      {
         super(data,blendMode,"main");
         params.alpha.value = new Vector.<Number>();
         params.channel.value = new Vector.<Number>();
         this.channel = channel;
         this.alpha = alpha;
         this.texture = texture;
      }
      
      override public function init(material:Material3D, index:int, pass:int) : void
      {
         if(Boolean(params.mask.value) && params.mask.value[0] > 0)
         {
            material.flags |= Material3D.FLAG_MASK;
         }
      }
      
      public function get alpha() : Number
      {
         return params.alpha.value[0];
      }
      
      public function set alpha(value:Number) : void
      {
         params.alpha.value[0] = value;
      }
      
      private function setParamValue(param:FLSLParam, index:int, value:Number, def:Array) : void
      {
         if(!param.value)
         {
            param.value = Vector.<Number>(def);
         }
         param.value[index] = value;
      }
      
      public function get offsetX() : Number
      {
         return params.offset.value[0];
      }
      
      public function set offsetX(value:Number) : void
      {
         this.setParamValue(params.offset,0,value,[0,0,0,0]);
      }
      
      public function get offsetY() : Number
      {
         return params.offset.value[1];
      }
      
      public function set offsetY(value:Number) : void
      {
         this.setParamValue(params.offset,1,value,[0,0,0,0]);
      }
      
      public function get repeatX() : Number
      {
         return params.repeat.value[0];
      }
      
      public function set repeatX(value:Number) : void
      {
         this.setParamValue(params.repeat,0,value,[1,1,1,1]);
      }
      
      public function get repeatY() : Number
      {
         return params.repeat.value[1];
      }
      
      public function set repeatY(value:Number) : void
      {
         this.setParamValue(params.repeat,1,value,[1,1,1,1]);
      }
      
      public function get texture() : Texture3D
      {
         return params.texture.value;
      }
      
      public function set texture(value:Texture3D) : void
      {
         params.texture.value = value;
      }
      
      public function get channel() : int
      {
         return params.channel.value[0];
      }
      
      public function set channel(value:int) : void
      {
         this.setParamValue(params.channel,0,value,[0,0,0,0]);
      }
   }
}

