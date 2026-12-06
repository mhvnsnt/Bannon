package flare.materials
{
   import flare.basic.Scene3D;
   import flare.core.Pivot3D;
   import flare.core.Surface3D;
   import flare.system.Device3D;
   import flash.display3D.Context3DBlendFactor;
   import flash.display3D.Context3DTriangleFace;
   import flash.events.Event;
   import flash.events.EventDispatcher;
   
   public class Material3D extends EventDispatcher
   {
      
      public static const BLEND_NONE:int = 0;
      
      public static const BLEND_ADDITIVE:int = 1;
      
      public static const BLEND_ALPHA_BLENDED:int = 2;
      
      public static const BLEND_MULTIPLY:int = 3;
      
      public static const BLEND_SCREEN:int = 4;
      
      public static const FLAG_SKIN1:uint = 1 << 0;
      
      public static const FLAG_SKIN2:uint = 1 << 1;
      
      public static const FLAG_SKIN3:uint = 1 << 2;
      
      public static const FLAG_SKIN4:uint = 1 << 3;
      
      public static const FLAG_MASK:uint = 1 << 4;
      
      public var name:String;
      
      public var depthWrite:Boolean = true;
      
      public var depthCompare:String = "lessEqual";
      
      public var cullFace:String = Device3D.defaultCullFace;
      
      public var sourceFactor:String = Device3D.defaultSourceFactor;
      
      public var destFactor:String = Device3D.defaultDestFactor;
      
      public var flags:uint;
      
      private var _blendMode:int = 0;
      
      internal var _scene:Scene3D;
      
      public function Material3D(name:String = "")
      {
         super();
         this.name = name;
      }
      
      public function dispose() : void
      {
         this.download();
      }
      
      public function download() : void
      {
         if(this._scene)
         {
            this._scene.removeEventListener(Event.CONTEXT3D_CREATE,this.context3DEvent);
            this._scene.materials.splice(this._scene.materials.indexOf(this),1);
            this._scene = null;
         }
      }
      
      public function upload(scene:Scene3D) : void
      {
         if(!scene)
         {
            throw new Error("Parameter scene can not be null.");
         }
         if(this._scene)
         {
            return;
         }
         this._scene = scene;
         if(this._scene.materials.indexOf(this) == -1)
         {
            this._scene.materials.push(this);
         }
         if(scene.context)
         {
            this.context3DEvent();
         }
         scene.addEventListener(Event.CONTEXT3D_CREATE,this.context3DEvent,false,0,true);
      }
      
      protected function context3DEvent(e:Event = null) : void
      {
      }
      
      public function get scene() : Scene3D
      {
         return this._scene;
      }
      
      public function validate(surf:Surface3D) : Boolean
      {
         return true;
      }
      
      public function clone() : Material3D
      {
         var m:Material3D = new Material3D(this.name);
         m.name = this.name;
         m.transparent = this.transparent;
         m.twoSided = this.twoSided;
         m.depthWrite = this.depthWrite;
         m.cullFace = this.cullFace;
         m.sourceFactor = this.sourceFactor;
         m.destFactor = this.destFactor;
         return m;
      }
      
      public function draw(pivot:Pivot3D, surf:Surface3D, firstIndex:int = 0, count:int = -1) : void
      {
         if(!this._scene)
         {
            this.upload(pivot.scene);
         }
         if(!surf.scene)
         {
            surf.upload(this._scene);
         }
         ++Device3D.drawCalls;
         Device3D.trianglesDrawn += count;
      }
      
      public function get transparent() : Boolean
      {
         return this.sourceFactor == Context3DBlendFactor.SOURCE_ALPHA && this.destFactor == Context3DBlendFactor.ONE_MINUS_SOURCE_ALPHA;
      }
      
      public function set transparent(value:Boolean) : void
      {
         if(value)
         {
            this.sourceFactor = Context3DBlendFactor.SOURCE_ALPHA;
            this.destFactor = Context3DBlendFactor.ONE_MINUS_SOURCE_ALPHA;
         }
         else
         {
            this.sourceFactor = Context3DBlendFactor.ONE;
            this.destFactor = Context3DBlendFactor.ZERO;
         }
      }
      
      public function get twoSided() : Boolean
      {
         return this.cullFace == Context3DTriangleFace.NONE;
      }
      
      public function set twoSided(value:Boolean) : void
      {
         if(value)
         {
            this.cullFace = Context3DTriangleFace.NONE;
         }
         else
         {
            this.cullFace = Context3DTriangleFace.BACK;
         }
      }
      
      public function get blendMode() : int
      {
         return this._blendMode;
      }
      
      public function set blendMode(value:int) : void
      {
         this._blendMode = value;
         switch(this._blendMode)
         {
            case BLEND_NONE:
               this.sourceFactor = Context3DBlendFactor.ONE;
               this.destFactor = Context3DBlendFactor.ZERO;
               break;
            case BLEND_ADDITIVE:
               this.sourceFactor = Context3DBlendFactor.ONE;
               this.destFactor = Context3DBlendFactor.ONE;
               break;
            case BLEND_ALPHA_BLENDED:
               this.sourceFactor = Context3DBlendFactor.ONE;
               this.destFactor = Context3DBlendFactor.ONE_MINUS_SOURCE_ALPHA;
               break;
            case BLEND_MULTIPLY:
               this.sourceFactor = Context3DBlendFactor.DESTINATION_COLOR;
               this.destFactor = Context3DBlendFactor.ONE_MINUS_SOURCE_ALPHA;
               break;
            case BLEND_SCREEN:
               this.sourceFactor = Context3DBlendFactor.ONE;
               this.destFactor = Context3DBlendFactor.ONE_MINUS_SOURCE_COLOR;
         }
      }
      
      override public function toString() : String
      {
         return "[object Material3D name:" + this.name + "]";
      }
   }
}

