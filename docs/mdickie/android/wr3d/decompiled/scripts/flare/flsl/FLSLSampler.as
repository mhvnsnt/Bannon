package flare.flsl
{
   import flare.core.Texture3D;
   
   public class FLSLSampler extends FLSL
   {
      
      public static const FORMAT_RGBA:int = 0;
      
      public static const FORMAT_COMPRESSED:int = 1;
      
      public static const FORMAT_COMPRESSED_ALPHA:int = 2;
      
      public static const TYPE_2D:int = 0;
      
      public static const TYPE_CUBE:int = 1;
      
      public static const WRAP_CLAMP:int = 0;
      
      public static const WRAP_REPEAT:int = 1;
      
      public static const MIP_NONE:int = 0;
      
      public static const MIP_NEAREST:int = 1;
      
      public static const MIP_LINEAR:int = 2;
      
      public static const FILTER_NEAREST:int = 0;
      
      public static const FILTER_LINEAR:int = 1;
      
      public static const OPTION_CENTROID:int = 1 << 0;
      
      public static const OPTION_SINGLE:int = 1 << 1;
      
      public static const OPTION_DEPTH:int = 1 << 2;
      
      public var type:int = 0;
      
      public var format:int = 0;
      
      public var mip:int = 2;
      
      public var filter:int = 1;
      
      public var wrap:int = 1;
      
      public var bias:int = 0;
      
      public var options:int;
      
      public var optimizeForRenderToTexture:Boolean = false;
      
      public var request:String;
      
      public var width:int = 0;
      
      public var height:int = 0;
      
      public var value:Texture3D;
      
      public var order:int = 0;
      
      public var ui:String;
      
      public function FLSLSampler(value:Texture3D = null, type:int = 0)
      {
         super();
         this.varType = type == TYPE_2D ? SAMPLER2D : SAMPLERCUBE;
         this.type = type;
         this.value = value;
      }
      
      public function clone() : FLSLSampler
      {
         var s:FLSLSampler = new FLSLSampler(this.value,this.type);
         s.mip = this.mip;
         s.filter = this.filter;
         s.wrap = this.wrap;
         s.bias = this.bias;
         s.options = this.options;
         s.optimizeForRenderToTexture = this.optimizeForRenderToTexture;
         s.request = this.request;
         s.width = this.width;
         s.height = this.height;
         s.name = name;
         s.varType = varType;
         s.semantic = semantic;
         s.order = this.order;
         s.ui = this.ui;
         return s;
      }
   }
}

