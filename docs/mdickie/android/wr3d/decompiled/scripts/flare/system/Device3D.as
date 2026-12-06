package flare.system
{
   import flare.basic.*;
   import flare.core.*;
   import flare.flsl.*;
   import flare.materials.*;
   import flash.display.*;
   import flash.display3D.*;
   import flash.display3D.textures.*;
   import flash.geom.*;
   
   public final class Device3D
   {
      
      public static var scene:Scene3D;
      
      public static var camera:Camera3D;
      
      public static var viewPort:Rectangle;
      
      public static var drawCalls:int;
      
      public static var trianglesDrawn:int;
      
      public static var objectsDrawn:int;
      
      private static var v:int;
      
      public static var frameCount:int;
      
      public static var usedSamples:int;
      
      public static var usedBuffers:int;
      
      public static var lastMaterial:Material3D;
      
      public static var context:Context3D;
      
      public static var program:Program3D;
      
      public static var cullFace:String;
      
      public static var sourceFactor:String;
      
      public static var destFactor:String;
      
      public static var depthWrite:Boolean;
      
      public static var depthCompare:String;
      
      public static var profile:String = "baseline";
      
      public static const global:Matrix3D = new Matrix3D();
      
      public static const invGlobal:Matrix3D = new Matrix3D();
      
      public static const view:Matrix3D = new Matrix3D();
      
      public static const cameraGlobal:Matrix3D = new Matrix3D();
      
      public static const viewProj:Matrix3D = new Matrix3D();
      
      public static const worldViewProj:Matrix3D = new Matrix3D();
      
      public static const worldView:Matrix3D = new Matrix3D();
      
      public static const proj:Matrix3D = new Matrix3D();
      
      public static var forceTextureInitialization:Boolean = true;
      
      public static const special0:Matrix3D = new Matrix3D();
      
      public static const special1:Matrix3D = new Matrix3D();
      
      public static const special2:Matrix3D = new Matrix3D();
      
      public static const temporal0:Matrix3D = new Matrix3D();
      
      public static const temporal1:Matrix3D = new Matrix3D();
      
      private static var _maxBonesPerVertex:int = 2;
      
      public static var maxBonesPerSurface:int = 34;
      
      public static var nullBitmapData:BitmapData = new BitmapData(64,64,true,4294967295);
      
      public static var maxTextureSize:int = 2048;
      
      public static var defaultSourceFactor:String = Context3DBlendFactor.ONE;
      
      public static var defaultDestFactor:String = Context3DBlendFactor.ZERO;
      
      public static var defaultCullFace:String = Context3DTriangleFace.BACK;
      
      public static var invertCullFace:Boolean = false;
      
      public static var ignoreStates:Boolean = false;
      
      public static const bones:Vector.<Number> = new Vector.<Number>(maxBonesPerSurface * 4 * 3);
      
      public static const ambient:Vector.<Number> = new Vector.<Number>(4,true);
      
      public static const random:Vector.<Number> = new Vector.<Number>(4,true);
      
      public static const time:Vector.<Number> = new Vector.<Number>(4,true);
      
      public static const sin_time:Vector.<Number> = new Vector.<Number>(4,true);
      
      public static const cos_time:Vector.<Number> = new Vector.<Number>(4,true);
      
      public static const mouse:Vector.<Number> = new Vector.<Number>(4,true);
      
      public static const cam:Vector.<Number> = new Vector.<Number>(4,true);
      
      public static const nearFar:Vector.<Number> = new Vector.<Number>(4,true);
      
      public static const screen:Vector.<Number> = new Vector.<Number>(4,true);
      
      public static const dirLight:Vector.<Number> = new Vector.<Number>(4);
      
      public static const dirColor:Vector.<Number> = new Vector.<Number>(4);
      
      public static const pointLight:Vector.<Number> = new Vector.<Number>(0);
      
      public static const pointColor:Vector.<Number> = new Vector.<Number>(0);
      
      public static var samplers:Vector.<TextureBase> = new Vector.<TextureBase>(8,true);
      
      private static var h:int = 0;
      
      while(h < 8)
      {
         v = 0;
         while(v < 8)
         {
            nullBitmapData.fillRect(new Rectangle(h * 8,v * 8,8,8),(h % 2 + v % 2) % 2 == 0 ? uint(4294967295) : uint(4289769648));
            var scene:int = int(v + 1);
            v = scene;
         }
         scene = int(h + 1);
         h = scene;
      }
      
      public function Device3D()
      {
         super();
      }
      
      public static function get maxBonesPerVertex() : int
      {
         return _maxBonesPerVertex;
      }
      
      public static function set maxBonesPerVertex(value:int) : void
      {
         if(value < 1 || value > 4)
         {
            throw new Error("maxBonesPerVertex should be from 1 to 4 but was set to " + value);
         }
         _maxBonesPerVertex = value;
      }
      
      public static function setTextureAt(i:int, texture:TextureBase) : void
      {
         if(samplers[i] != texture)
         {
            samplers[i] = texture;
            context.setTextureAt(i,texture);
         }
      }
      
      public static function setProgram(p:Program3D) : void
      {
         if(program != p)
         {
            program = p;
            context.setProgram(p);
         }
      }
      
      public static function setCulling(triangleFace:String) : void
      {
         if(cullFace != triangleFace)
         {
            cullFace = triangleFace;
            context.setCulling(triangleFace);
         }
      }
      
      public static function setDepthTest(depthMask:Boolean, passCompareMode:String) : void
      {
         if(depthWrite != depthMask || passCompareMode != depthCompare)
         {
            depthWrite = depthMask;
            depthCompare = passCompareMode;
            context.setDepthTest(depthMask,passCompareMode);
         }
      }
      
      public static function setBlendFactors(source:String, destination:String) : void
      {
         if(sourceFactor != source || destination != destFactor)
         {
            sourceFactor = source;
            destFactor = destination;
            context.setBlendFactors(source,destination);
         }
      }
   }
}

