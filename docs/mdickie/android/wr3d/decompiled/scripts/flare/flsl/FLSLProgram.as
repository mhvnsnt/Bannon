package flare.flsl
{
   import flash.display3D.*;
   import flash.display3D.textures.*;
   import flash.events.*;
   import flash.geom.*;
   import flash.utils.*;
   
   public class FLSLProgram
   {
      
      public var debug:String;
      
      public var name:String;
      
      public var samplers:Vector.<FLSLSampler> = new Vector.<FLSLSampler>();
      
      public var inputs:Vector.<FLSLInput> = new Vector.<FLSLInput>();
      
      public var matrix:Vector.<FLSLMatrix> = new Vector.<FLSLMatrix>();
      
      public var params:Vector.<FLSLParam> = new Vector.<FLSLParam>();
      
      public var pTarget:Vector.<String> = new Vector.<String>();
      
      public var mTarget:Vector.<String> = new Vector.<String>();
      
      public var pOffset:Vector.<int> = new Vector.<int>();
      
      public var mOffset:Vector.<int> = new Vector.<int>();
      
      public var program:Program3D;
      
      public var vertexBytes:ByteArray;
      
      public var fragmentBytes:ByteArray;
      
      public var vertexConstants:Vector.<Number> = new Vector.<Number>();
      
      public var fragmentConstants:Vector.<Number> = new Vector.<Number>();
      
      public var cullFace:String = "back";
      
      public var sourceFactor:String = "one";
      
      public var destFactor:String = "zero";
      
      public var depthCompare:String = "lessEqual";
      
      public var depthWrite:Boolean = true;
      
      public var scissor:Rectangle;
      
      public var stencilEnabled:Boolean = false;
      
      public var stencilReferenceValue:int;
      
      public var stencilReadMask:int = 255;
      
      public var stencilWriteMask:int = 255;
      
      public var stencilTriangleFace:String = "frontAndBack";
      
      public var stencilCompareMode:String = "always";
      
      public var stencilOnPass:String = "keep";
      
      public var stencilOnBothPass:String = "keep";
      
      public var stencilOnDepthFail:String = "keep";
      
      public var colorMask:Vector.<Boolean>;
      
      public var surface:FLSLSurface;
      
      public var target:FLSLSampler;
      
      public var targetEnableDepthAndStencil:Boolean = false;
      
      public var targetAntiAlias:int = 0;
      
      public var targetSurfaceSelector:int = 0;
      
      public function FLSLProgram()
      {
         super();
      }
      
      public function dispose() : void
      {
         var s:FLSLSampler = null;
         for each(s in this.samplers)
         {
            if(s.value)
            {
               s.value.download();
            }
         }
         this.samplers = null;
         this.inputs = null;
         this.matrix = null;
         this.params = null;
         this.surface = null;
         if(this.target)
         {
            this.target.value.dispose();
            this.target = null;
         }
      }
      
      public function clone() : FLSLProgram
      {
         var s:FLSLSampler = null;
         var m:FLSLMatrix = null;
         var p:FLSLParam = null;
         var prg:FLSLProgram = new FLSLProgram();
         for each(s in this.samplers)
         {
            prg.samplers.push(s.clone());
         }
         for each(m in this.matrix)
         {
            prg.matrix.push(m.clone());
         }
         for each(p in this.params)
         {
            prg.params.push(p.clone());
         }
         prg.inputs = this.inputs;
         prg.pTarget = this.pTarget;
         prg.mTarget = this.mTarget;
         prg.pOffset = this.pOffset;
         prg.mOffset = this.mOffset;
         prg.vertexBytes = this.vertexBytes;
         prg.fragmentBytes = this.fragmentBytes;
         prg.vertexConstants = this.vertexConstants;
         prg.fragmentConstants = this.fragmentConstants;
         prg.cullFace = this.cullFace;
         prg.sourceFactor = this.sourceFactor;
         prg.destFactor = this.destFactor;
         prg.depthCompare = this.depthCompare;
         prg.depthWrite = this.depthWrite;
         prg.scissor = this.scissor;
         prg.stencilEnabled = this.stencilEnabled;
         prg.stencilReferenceValue = this.stencilReferenceValue;
         prg.stencilReadMask = this.stencilReadMask;
         prg.stencilWriteMask = this.stencilWriteMask;
         prg.stencilTriangleFace = this.stencilTriangleFace;
         prg.stencilCompareMode = this.stencilCompareMode;
         prg.stencilOnPass = this.stencilOnPass;
         prg.stencilOnBothPass = this.stencilOnBothPass;
         prg.stencilOnDepthFail = this.stencilOnDepthFail;
         prg.colorMask = this.colorMask;
         prg.surface = this.surface;
         prg.target = this.target;
         prg.targetEnableDepthAndStencil = this.targetEnableDepthAndStencil;
         prg.targetAntiAlias = this.targetAntiAlias;
         prg.targetSurfaceSelector = this.targetSurfaceSelector;
         return prg;
      }
      
      public function getParamByName(name:String, index:int = 0) : FLSLParam
      {
         var l:int = int(this.params.length);
         for(var s:int = 0; s < l; s++)
         {
            if(name == this.params[s].name && --index < 0)
            {
               return this.params[s];
            }
         }
         return null;
      }
      
      public function getSamplerByName(name:String, index:int = 0) : FLSLSampler
      {
         var l:int = int(this.samplers.length);
         for(var s:int = 0; s < l; s++)
         {
            if(name == this.samplers[s].name && --index < 0)
            {
               return this.samplers[s];
            }
         }
         return null;
      }
   }
}

