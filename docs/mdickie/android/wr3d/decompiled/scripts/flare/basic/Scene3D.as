package flare.basic
{
   import flare.*;
   import flare.collisions.*;
   import flare.core.*;
   import flare.events.*;
   import flare.flsl.*;
   import flare.loaders.*;
   import flare.materials.*;
   import flare.materials.filters.*;
   import flare.physics.*;
   import flare.primitives.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.display.*;
   import flash.display3D.*;
   import flash.display3D.textures.*;
   import flash.events.*;
   import flash.geom.*;
   import flash.system.*;
   import flash.ui.*;
   import flash.utils.*;
   
   public class Scene3D extends Pivot3D
   {
      
      private static var _stages3d:int;
      
      public static const UPDATE_EVENT:String = "update";
      
      public static const RENDER_EVENT:String = "render";
      
      public static const PAUSED_EVENT:String = "paused";
      
      public static const POSTUPDATE_EVENT:String = "postUpdate";
      
      public static const POSTRENDER_EVENT:String = "postRender";
      
      public static const OVERLAY_EVENT:String = "overlay";
      
      public static const COMPLETE_EVENT:String = "complete";
      
      public static const PROGRESS_EVENT:String = "progress";
      
      private static var _temp:Vector3D = new Vector3D();
      
      public static const SORT_NONE:int = 0;
      
      public static const SORT_FRONT_TO_BACK:int = 1;
      
      public static const SORT_BACK_TO_FRONT:int = 2;
      
      private var _prEvent:Event = new Event(POSTRENDER_EVENT,false,true);
      
      private var _pausedEvent:Event = new Event(PAUSED_EVENT,false,true);
      
      private var _updateEvent:Event = new Event(UPDATE_EVENT,false,true);
      
      private var _postUpdateEvent:Event = new Event(POSTUPDATE_EVENT,false,true);
      
      private var _renderEvent:Event = new Event(RENDER_EVENT,false,true);
      
      private var _overlayEvent:Event = new Event(OVERLAY_EVENT,false,true);
      
      private var _container:DisplayObjectContainer;
      
      private var _stage:Stage;
      
      private var _renderCount:int;
      
      private var _updateCount:int;
      
      private var _rendersPerSecond:int;
      
      private var _updatesPerSecond:int;
      
      private var _renderTime:int;
      
      private var _updateTime:int;
      
      private var _timer:int;
      
      private var _profile:String;
      
      private var _stageIndex:int;
      
      private var _paused:Boolean;
      
      private var _camera:Camera3D;
      
      private var _stage3D:Stage3D;
      
      private var _viewPort:Rectangle;
      
      private var _antialias:int = 2;
      
      private var _showMenu:Boolean = true;
      
      private var _showLogo:Boolean = true;
      
      private var _autoResize:Boolean = false;
      
      private var _clipped:Boolean = false;
      
      private var _dispatchRenderEvent:Boolean = false;
      
      private var _context:Context3D;
      
      private var _updateLength:int;
      
      private var _renderLength:int;
      
      private var _updateIndex:int;
      
      private var _renderIndex:int;
      
      private var _interactive:MouseCollision = new MouseCollision();
      
      private var _enableUpdateAndRender:Boolean = true;
      
      private var _frameCount:int;
      
      private var _input:Boolean;
      
      private var _targetQuad:Quad;
      
      public var allowImportSettings:Boolean = true;
      
      public var physics:Physics = new Physics();
      
      public var clearColor:Vector3D = new Vector3D(0.25,0.25,0.25,1);
      
      public var lights:LightFilter;
      
      public var library:Library3D;
      
      public var skipFrames:Boolean = false;
      
      public var materials:Vector.<Material3D> = new Vector.<Material3D>();
      
      public var surfaces:Vector.<Surface3D> = new Vector.<Surface3D>();
      
      public var textures:Vector.<Texture3D> = new Vector.<Texture3D>();
      
      private var _secondTargetTexture:Texture3D;
      
      private var _targetTexture:Texture3D;
      
      private var _targetMaterial:Material3D;
      
      private var _quadMaterial:QuadMaterial = new QuadMaterial();
      
      public var targetFilters:Vector.<Material3D> = new Vector.<Material3D>();
      
      public var autoDispose:Boolean = false;
      
      private var _currTime:Number;
      
      private var _time:Number;
      
      private var _tick:Number;
      
      private var _updated:Boolean;
      
      private var _startTime:Number;
      
      private var _frameRate:Number;
      
      public var ignoreInvisibleUnderMouse:Boolean = true;
      
      private var _fist:*;
      
      private var _mouseEnabled:Boolean = true;
      
      private var _info:CollisionInfo;
      
      private var _last:CollisionInfo = new CollisionInfo();
      
      private var _lastCursor:String;
      
      private var _down:Mesh3D;
      
      private var _updateStaticIndex:Dictionary = new Dictionary(true);
      
      private var _updateList:Vector.<Pivot3D> = new Vector.<Pivot3D>();
      
      private var _renderList:Vector.<Pivot3D> = new Vector.<Pivot3D>();
      
      private var _lights:Vector.<Light3D> = new Vector.<Light3D>();
      
      private var _layers:Vector.<LayerSort>;
      
      public function Scene3D(container:DisplayObjectContainer, file:String = "")
      {
         super("Scene");
         this.library = new Library3D();
         this.library.addEventListener("progress",dispatchEvent,false,0,true);
         this.library.addEventListener("complete",dispatchEvent,false,0,true);
         this.library.addEventListener("ioError",dispatchEvent,false,0,true);
         this.profile = Device3D.profile;
         this._camera = new Camera3D("Default_Scene_Camera");
         this._camera.parent = this;
         Device3D.scene = this;
         Device3D.camera = this.camera;
         this.lights = new LightFilter(LightFilter.SAMPLED,0,1,true);
         this.lights.scene = this;
         this.frameRate = 45;
         this._container = container;
         if(this._container.stage)
         {
            this.addedToStageEvent();
         }
         else
         {
            this._container.addEventListener(Event.ADDED_TO_STAGE,this.addedToStageEvent,false,0,true);
         }
         if(Boolean(file) && file != "")
         {
            this.addChildFromFile(file,this);
         }
         this.registerClass(ZF3DLoader);
         this.registerClass(Flare3DLoader2);
      }
      
      override public function dispose() : void
      {
         this.freeMemory();
         super.dispose();
         if(Device3D.scene == this)
         {
            Device3D.scene = null;
         }
         if(Device3D.camera == this.camera)
         {
            Device3D.camera = null;
         }
         if(this.library)
         {
            this.library.dispose();
            this.library = null;
         }
         if(this.lights)
         {
            this.lights.dispose();
            this.lights = null;
         }
         this.camera = null;
         if(this._container.stage)
         {
            this.autoResize = false;
            this._container.stage.removeEventListener(MouseEvent.MOUSE_DOWN,this.mouseDownEvent);
            this._container.stage.removeEventListener(MouseEvent.MOUSE_UP,this.mouseUpEvent);
            this._container.stage.removeEventListener(MouseEvent.MOUSE_MOVE,this.mouseMoveEvent);
            this._container.stage.removeEventListener(MouseEvent.MOUSE_WHEEL,this.mouseWheelEvent);
         }
         try
         {
            if(this._showMenu)
            {
               this._container.contextMenu = null;
            }
         }
         catch(e:*)
         {
         }
         this._container.removeEventListener(Event.ENTER_FRAME,this.enterFrameEvent);
         this._container = null;
         this._stage3D.removeEventListener(Event.CONTEXT3D_CREATE,this.stageContextEvent);
         this._stage3D = null;
         if(this._context)
         {
            this._context.dispose();
            this._context = null;
         }
         this._info = null;
         this._last = null;
         this._down = null;
         this._updateStaticIndex = null;
         this._renderList = null;
         this._updateList = null;
         this._lights = null;
         this._layers = null;
         this._interactive.dispose();
         this._interactive = null;
         this._prEvent = null;
         this._pausedEvent = null;
         this._container = null;
         this._viewPort = null;
         this._fist = null;
         _stages3d -= 1 << this._stageIndex;
         Mouse.cursor = this._lastCursor || MouseCursor.AUTO;
         this._lastCursor = null;
      }
      
      private function addedToStageEvent(e:Event = null) : void
      {
         this._container.removeEventListener(Event.ADDED_TO_STAGE,this.addedToStageEvent);
         this._stage = this._container.stage;
         if(_stages3d == 0)
         {
            this._input = true;
         }
         if(this._input)
         {
            Input3D.initialize(this._stage);
         }
         this._stage.addEventListener(MouseEvent.MOUSE_DOWN,this.mouseDownEvent,false,0,true);
         this._stage.addEventListener(MouseEvent.MOUSE_UP,this.mouseUpEvent,false,0,true);
         this._stage.addEventListener(MouseEvent.MOUSE_MOVE,this.mouseMoveEvent,false,0,true);
         this._stage.addEventListener(MouseEvent.MOUSE_WHEEL,this.mouseWheelEvent,false,0,true);
         this._container.addEventListener(Event.REMOVED_FROM_STAGE,this.removedFromStageEvent,false,0,true);
         this._stageIndex = -1;
         if((_stages3d & 1) == 0)
         {
            this._stageIndex = 0;
         }
         else if((_stages3d & 2) == 0)
         {
            this._stageIndex = 1;
         }
         else if((_stages3d & 4) == 0)
         {
            this._stageIndex = 2;
         }
         else if((_stages3d & 8) == 0)
         {
            this._stageIndex = 3;
         }
         if(this._stageIndex >= 0)
         {
            _stages3d |= 1 << this._stageIndex;
            this._stage3D = this._stage.stage3Ds[this._stageIndex];
            this._stage3D.addEventListener(Event.CONTEXT3D_CREATE,this.stageContextEvent,false,0,true);
            try
            {
               this._stage3D.requestContext3D.call(this,Context3DRenderMode.AUTO,this.profile);
            }
            catch(e:*)
            {
               trace("Unsuported profile",profile);
               _stage3D.requestContext3D(Context3DRenderMode.AUTO);
            }
            this.autoResize = this._autoResize;
            return;
         }
         throw new Error("No more Stage3D\'s availables.");
      }
      
      private function removedFromStageEvent(e:Event) : void
      {
         removeEventListener(Event.REMOVED_FROM_STAGE,this.removedFromStageEvent);
         this._stage.removeEventListener(MouseEvent.MOUSE_DOWN,this.mouseDownEvent);
         this._stage.removeEventListener(MouseEvent.MOUSE_UP,this.mouseUpEvent);
         this._stage.removeEventListener(MouseEvent.MOUSE_MOVE,this.mouseMoveEvent);
         this._stage.removeEventListener(MouseEvent.MOUSE_WHEEL,this.mouseWheelEvent);
         this._stage.removeEventListener(Event.RESIZE,this.resizeStageEvent);
         this._stage = null;
         if(this.autoDispose)
         {
            this.dispose();
         }
      }
      
      private function stageContextEvent(e:Event) : void
      {
         if(Boolean(this._showMenu) && Boolean(this._container) && this._context == null)
         {
            try
            {
               if(!this._container.contextMenu)
               {
                  this._container.contextMenu = new ContextMenu();
               }
               DisplayObjectContainer(this._container.root).contextMenu["customItems"].push(new ContextMenuItem("Flare3D " + Flare3D.version));
            }
            catch(e:Error)
            {
            }
         }
         this._context = this._stage3D.context3D;
         if(this._context.driverInfo.indexOf("Software") != -1)
         {
            trace("WARNING: you are running in software mode!");
         }
         if(!this._viewPort)
         {
            this.setViewport(0,0,this._stage.stageWidth,this._stage.stageHeight,this._antialias);
         }
         else
         {
            this._stage3D.x = this._viewPort.x;
            this._stage3D.y = this._viewPort.y;
            this._context.configureBackBuffer(this._viewPort.width,this._viewPort.height,this._antialias,true);
         }
         if(this._enableUpdateAndRender)
         {
            this._container.addEventListener(Event.ENTER_FRAME,this.enterFrameEvent);
         }
         dispatchEvent(e);
      }
      
      public function set backgroundColor(value:int) : void
      {
         this.clearColor.z = (value & 0xFF) / 255;
         this.clearColor.y = (value >> 8 & 0xFF) / 255;
         this.clearColor.x = (value >> 16 & 0xFF) / 255;
      }
      
      public function get backgroundColor() : int
      {
         return int(this.clearColor.x * 255) << 16 | int(this.clearColor.y * 255) << 8 | int(this.clearColor.z * 255);
      }
      
      public function setViewport(x:Number = 0, y:Number = 0, width:Number = 640, height:Number = 480, antialias:int = 0) : void
      {
         if(width < 50)
         {
            width = 50;
         }
         if(height < 50)
         {
            height = 50;
         }
         if(Boolean(this._context) && this._context.driverInfo.indexOf("Software") != -1)
         {
            if(width > 2048)
            {
               width = 2048;
            }
            if(height > 2048)
            {
               height = 2048;
            }
         }
         if(Boolean(this._viewPort && this._viewPort.x == x && this._viewPort.y == y && this._viewPort.width == width) && Boolean(this._viewPort.height == height) && this._antialias == antialias)
         {
            return;
         }
         if(!this._viewPort)
         {
            this._viewPort = new Rectangle();
         }
         this._viewPort.x = x;
         this._viewPort.y = y;
         this._viewPort.width = width;
         this._viewPort.height = height;
         if(this._camera)
         {
            this._camera.updateProjectionMatrix();
         }
         if(Boolean(this._stage3D) && Boolean(this._stage3D.context3D))
         {
            try
            {
               this._stage3D.x = this._viewPort.x;
               this._stage3D.y = this._viewPort.y;
               this._context.configureBackBuffer(this._viewPort.width,this._viewPort.height,this._antialias,true);
            }
            catch(err:*)
            {
               trace(err);
            }
         }
      }
      
      public function get camera() : Camera3D
      {
         return this._camera;
      }
      
      public function set camera(value:Camera3D) : void
      {
         this._camera = value;
      }
      
      public function drawQuadTexture(texture:Texture3D, x:Number, y:Number, width:Number, height:Number, material:Material3D = null, sourceFactor:String = "sourceAlpha", destFactor:String = "oneMinusSourceAlpha") : void
      {
         if(!material)
         {
            this._quadMaterial.texture = texture;
            this._quadMaterial.programs[0].sourceFactor = sourceFactor;
            this._quadMaterial.programs[0].destFactor = destFactor;
         }
         this._targetQuad = this._targetQuad || new Quad("screen_quad",0,0,0,0,false);
         this._targetQuad.setTo(x,y,width,height);
         this._targetQuad.draw(false,material || this._quadMaterial);
      }
      
      private function enterFrameEvent(e:Event) : void
      {
         var length:int = 0;
         var textureA:TextureBase = null;
         var textureB:TextureBase = null;
         var f:int = 0;
         if(!this._stage)
         {
            return;
         }
         this._currTime = getTimer();
         if(this.skipFrames)
         {
            while(this._time < this._currTime)
            {
               ++this._updateCount;
               if(!this._paused)
               {
                  this.update();
               }
               else
               {
                  if(this._input)
                  {
                     Input3D.update();
                  }
                  dispatchEvent(this._pausedEvent);
               }
               this._time += this._tick;
               this._updated = true;
               if(!this._context)
               {
                  return;
               }
            }
            if(this._currTime - this._timer > 1000)
            {
               this._timer += 1000;
               this._updatesPerSecond = this._updateCount;
               this._rendersPerSecond = this._renderCount;
               this._renderCount = 0;
               this._updateCount = 0;
            }
         }
         else
         {
            if(!this._paused)
            {
               this.update();
            }
            else
            {
               if(this._input)
               {
                  Input3D.update();
               }
               dispatchEvent(this._pausedEvent);
            }
            this._updated = true;
         }
         Device3D.frameCount = this._frameCount++;
         Device3D.trianglesDrawn = 0;
         Device3D.drawCalls = 0;
         Device3D.objectsDrawn = 0;
         Device3D.camera = this.camera;
         Device3D.camera.updateProjectionMatrix();
         Device3D.cameraGlobal.copyFrom(Device3D.camera.world);
         Device3D.viewProj.copyFrom(Device3D.camera.viewProjection);
         Device3D.proj.copyFrom(Device3D.camera.projection);
         Device3D.view.copyFrom(Device3D.camera.view);
         Device3D.context = this._stage3D.context3D;
         Device3D.scene = this;
         if(Boolean(this._stage3D.context3D) && this._updated)
         {
            this._updated = false;
            if(!this._paused)
            {
               ++this._renderCount;
               this._renderTime = getTimer();
               this._context.clear(this.clearColor.x,this.clearColor.y,this.clearColor.z,this.clearColor.w);
               Device3D.setDepthTest(true,Context3DCompareMode.LESS_EQUAL);
               this._dispatchRenderEvent = true;
               if(Boolean(this.lights) && this.lights.renderShadows())
               {
                  if(!this.targetTexture)
                  {
                     this._context.setRenderToBackBuffer();
                  }
               }
               this.render(this._camera,false,this.targetTexture);
               if(hasEventListener(POSTRENDER_EVENT))
               {
                  this.dispatchEvent(this._prEvent);
               }
               if(this.targetTexture)
               {
                  this._targetQuad = this._targetQuad || new Quad("screen_quad",0,0,0,0,false);
                  this._targetQuad.setTo(0,0,this._viewPort.width,this._viewPort.height);
                  length = int(this.targetFilters.length);
                  if(length > 1 && !this._secondTargetTexture)
                  {
                     this._secondTargetTexture = new Texture3D(this._targetTexture.request as Point,true);
                     this._secondTargetTexture.mipMode = this._targetTexture.mipMode;
                     this._secondTargetTexture.filterMode = this._targetTexture.filterMode;
                     this._secondTargetTexture.wrapMode = this._targetTexture.wrapMode;
                     this._secondTargetTexture.bias = this._targetTexture.bias;
                     this._secondTargetTexture.upload(this);
                  }
                  textureA = this._targetTexture.texture;
                  textureB = this._secondTargetTexture ? this._secondTargetTexture.texture : null;
                  for(f = 0; f < length; f++)
                  {
                     if(f % 2 == 0)
                     {
                        this._targetTexture.texture = textureA;
                        if(f == length - 1)
                        {
                           this._context.setRenderToBackBuffer();
                        }
                        else
                        {
                           this._context.setRenderToTexture(textureB);
                        }
                        this._context.clear(this.clearColor.x,this.clearColor.y,this.clearColor.z,this.clearColor.w);
                     }
                     else
                     {
                        this._targetTexture.texture = textureB;
                        if(f == length - 1)
                        {
                           this._context.setRenderToBackBuffer();
                        }
                        else
                        {
                           this._context.setRenderToTexture(textureA);
                        }
                        this._context.clear(this.clearColor.x,this.clearColor.y,this.clearColor.z,this.clearColor.w);
                     }
                     this._targetQuad.draw(false,this.targetFilters[f]);
                  }
                  if(length == 0)
                  {
                     if(!this._targetMaterial)
                     {
                        this._targetMaterial = new QuadMaterial(this._targetTexture);
                     }
                     this._context.setRenderToBackBuffer();
                     this._targetQuad.draw(false,this._targetMaterial);
                  }
                  this._targetTexture.texture = textureA;
                  this.endFrame();
               }
               if(hasEventListener(OVERLAY_EVENT))
               {
                  dispatchEvent(this._overlayEvent);
               }
               this._context.present();
               this._renderTime = getTimer() - this._renderTime;
            }
            else if(hasEventListener(RENDER_EVENT))
            {
               dispatchEvent(this._renderEvent);
            }
         }
      }
      
      public function setupConstants() : void
      {
         var timer:int = getTimer();
         Device3D.time[0] = timer / 1000;
         Device3D.time[1] = timer / 2000;
         Device3D.time[2] = timer / 4000;
         Device3D.time[3] = timer / 16000;
         Device3D.cos_time[0] = Math.cos(Device3D.time[0]);
         Device3D.cos_time[1] = Math.cos(Device3D.time[1]);
         Device3D.cos_time[2] = Math.cos(Device3D.time[2]);
         Device3D.cos_time[3] = Math.cos(Device3D.time[3]);
         Device3D.sin_time[0] = Math.sin(Device3D.time[0]);
         Device3D.sin_time[1] = Math.sin(Device3D.time[1]);
         Device3D.sin_time[2] = Math.sin(Device3D.time[2]);
         Device3D.sin_time[3] = Math.sin(Device3D.time[3]);
         Device3D.mouse[0] = Input3D.mouseX;
         Device3D.mouse[1] = Input3D.mouseY;
         Device3D.mouse[2] = Input3D.mouseX / this._viewPort.width;
         Device3D.mouse[3] = Input3D.mouseY / this._viewPort.height;
         Device3D.screen[0] = this._viewPort.width;
         Device3D.screen[1] = this._viewPort.height;
         Device3D.screen[2] = 1 / this._viewPort.width;
         Device3D.screen[3] = 1 / this._viewPort.height;
         Device3D.random[0] = Math.random();
         Device3D.random[1] = Math.random();
         Device3D.random[2] = Math.random();
         Device3D.random[3] = Math.random();
         Device3D.lastMaterial = null;
         Device3D.program = null;
         Device3D.depthWrite = true;
         Device3D.depthCompare = null;
      }
      
      public function setupFrame(camera:Camera3D = null) : void
      {
         var l:LayerSort = null;
         Device3D.camera = camera || this._camera;
         Device3D.camera.updateProjectionMatrix();
         Device3D.cameraGlobal.copyFrom(Device3D.camera.world);
         Device3D.viewProj.copyFrom(Device3D.camera.viewProjection);
         Device3D.proj.copyFrom(Device3D.camera.projection);
         Device3D.view.copyFrom(Device3D.camera.view);
         Device3D.viewPort = Device3D.camera.viewPort || this._viewPort;
         Device3D.lastMaterial = null;
         Device3D.context = this._stage3D.context3D;
         Device3D.scene = this;
         Device3D.camera.getPosition(false,_temp);
         Device3D.cam[0] = _temp.x;
         Device3D.cam[1] = _temp.y;
         Device3D.cam[2] = _temp.z;
         Device3D.nearFar[0] = Device3D.camera.near;
         Device3D.nearFar[1] = Device3D.camera.far;
         Device3D.nearFar[2] = Device3D.camera.far - Device3D.camera.near;
         if(Boolean(Device3D.camera.viewPort) && Device3D.camera.clipRectangle)
         {
            this._context.setScissorRectangle(Device3D.camera.viewPort);
            this._clipped = true;
         }
         else if(this._clipped)
         {
            this._context.setScissorRectangle(null);
            this._clipped = false;
         }
         for each(l in this._layers)
         {
            if(l.active)
            {
               if(l.mode == SORT_BACK_TO_FRONT)
               {
                  this.sortByPriorityAsc(this._renderList,l.left,l.right);
               }
               else if(l.mode == SORT_FRONT_TO_BACK)
               {
                  this.sortByPriorityDesc(this._renderList,l.left,l.right);
               }
            }
         }
         if(this.lights)
         {
            this.lights.update();
         }
      }
      
      override public function draw(includeChildren:Boolean = true, material:Material3D = null) : void
      {
         throw new Error("The Scene3D can not be drawn, please use render method instead.");
      }
      
      override public function update() : void
      {
         if(this._input)
         {
            Input3D.update();
         }
         var t:int = getTimer();
         var doUpdate:Boolean = true;
         if(hasEventListener(UPDATE_EVENT))
         {
            doUpdate = dispatchEvent(this._updateEvent);
         }
         if(!doUpdate)
         {
            return;
         }
         this._updateLength = this._updateList.length;
         for(this._updateIndex = 0; this._updateIndex < this._updateLength; ++this._updateIndex)
         {
            this._updateList[this._updateIndex].update();
         }
         if(Boolean(this._updateList) && hasEventListener(POSTUPDATE_EVENT))
         {
            dispatchEvent(this._postUpdateEvent);
         }
         this._updateTime = getTimer() - t;
      }
      
      public function render(camera:Camera3D = null, clearDepth:Boolean = false, target:Texture3D = null) : void
      {
         if(!this._stage3D || !this._stage3D.context3D || !this._renderList)
         {
            return;
         }
         if(target)
         {
            if(!target.scene)
            {
               target.upload(this);
            }
            this._context.setRenderToTexture(target.texture,true,this._antialias);
            this._context.clear(this.clearColor.x,this.clearColor.y,this.clearColor.z,this.clearColor.w);
         }
         else if(clearDepth)
         {
            this._context.clear(0,0,0,0,1,0,Context3DClearMask.DEPTH);
         }
         var doRender:Boolean = true;
         if(this.lights)
         {
            this.lights.list = this._lights;
         }
         this.setupFrame(camera);
         this.setupConstants();
         if(!this._paused && this._dispatchRenderEvent)
         {
            this._dispatchRenderEvent = false;
            if(hasEventListener(RENDER_EVENT))
            {
               doRender = dispatchEvent(this._renderEvent);
            }
         }
         if(!this._renderList)
         {
            return;
         }
         if(doRender)
         {
            this._renderLength = this._renderList.length;
            for(this._renderIndex = 0; this._renderIndex < this._renderLength; ++this._renderIndex)
            {
               this._renderList[this._renderIndex].draw(false);
            }
         }
         if(target)
         {
            this._context.setRenderToBackBuffer();
         }
         this.endFrame();
      }
      
      public function endFrame() : void
      {
         var i:int = 0;
         i = 0;
         while(i < Device3D.usedSamples)
         {
            Device3D.setTextureAt(i,null);
            i++;
         }
         i = 0;
         while(i < Device3D.usedBuffers)
         {
            this._context.setVertexBufferAt(i,null);
            i++;
         }
         Device3D.setDepthTest(false,Context3DCompareMode.ALWAYS);
      }
      
      public function addTextureFromFile(request:*, optimizeForRenderToTexture:Boolean = false, format:int = 0, type:int = 0) : Texture3D
      {
         var texture:Texture3D = new Texture3D(request,optimizeForRenderToTexture,format,type);
         this.library.addItem(request,texture);
         this.library.push(texture);
         return texture;
      }
      
      public function addChildFromFile(request:*, parent:Pivot3D = null, loaderClass:Class = null) : Pivot3D
      {
         var obj:Pivot3D;
         var cl:Class = null;
         var loader:ILibraryExternalItem = null;
         var ext:String = null;
         if(request is String)
         {
            ext = request.substr(request.lastIndexOf(".") + 1).toLowerCase();
            if(loaderClass)
            {
               cl = loaderClass;
            }
            else if(ext == "f3d" || ext == "zf3d" || ext == "zip")
            {
               try
               {
                  cl = getDefinitionByName("flare.loaders::Flare3DLoader") as Class;
               }
               catch(e:Error)
               {
                  throw "flare.loaders::Flare3DLoader class not found! - you should include Flare3DLoader class";
               }
            }
            else if(ext == "dae")
            {
               try
               {
                  cl = getDefinitionByName("flare.loaders::ColladaLoader") as Class;
               }
               catch(e:Error)
               {
                  throw "flare.loaders::ColladaLoader class not found! - you should include ColladaLoader class";
               }
            }
            else if(ext == "obj")
            {
               try
               {
                  cl = getDefinitionByName("flare.loaders::OBJLoader") as Class;
               }
               catch(e:Error)
               {
                  throw "flare.loaders::OBJLoader class not found! - you should include OBJLoader class";
               }
            }
         }
         else if(request is ILibraryExternalItem)
         {
            loader = request as ILibraryExternalItem;
         }
         else
         {
            ext = "f3d";
            cl = Flare3DLoader;
         }
         obj = this.library.getItem(request) as Pivot3D;
         if(Boolean(obj) && Boolean(obj.transform))
         {
            obj = obj.clone();
            if(!parent)
            {
               addChild(obj as Pivot3D);
            }
         }
         else
         {
            if(!loader)
            {
               loader = new cl(request,parent,this);
            }
            obj = loader as Pivot3D;
            if(!parent)
            {
               addChild(obj as Pivot3D);
            }
            if(!this._fist && (ext == "f3d" || ext == "zf3d"))
            {
               this._fist = loader;
            }
            loader.addEventListener("complete",this.completeResourceEvent,false,0,true);
            this.library.push(loader);
            this.library.addItem(request,loader);
         }
         return obj as Pivot3D;
      }
      
      private function completeResourceEvent(e:Event) : void
      {
         if(this._camera.name != "Default_Scene_Camera")
         {
            return;
         }
         if(e.target == this._fist && e.target.hasOwnProperty("activeCamera") && Boolean(e.target.activeCamera))
         {
            this.camera = e.target.activeCamera;
            this._fist = true;
            this._camera.dirty = true;
         }
      }
      
      public function get loadProgress() : Number
      {
         return this.library.progress;
      }
      
      override public function get parent() : Pivot3D
      {
         return null;
      }
      
      override public function set parent(value:Pivot3D) : void
      {
      }
      
      public function resume() : void
      {
         if(Boolean(this._stage3D) && Boolean(this._stage3D.context3D))
         {
            this._context.clear(this.clearColor.x,this.clearColor.y,this.clearColor.z,this.clearColor.w);
            this.render();
            this._context.present();
         }
         this.frameRate = this._frameRate;
         this._frameCount = 0;
         this._paused = false;
      }
      
      public function pause() : void
      {
         this._paused = true;
      }
      
      public function get paused() : Boolean
      {
         return this._paused;
      }
      
      public function get antialias() : int
      {
         return this._antialias;
      }
      
      public function set antialias(value:int) : void
      {
         this._antialias = value;
         if(Boolean(this._viewPort) && Boolean(this._stage3D) && Boolean(this._context))
         {
            this._context.configureBackBuffer(this._viewPort.width,this._viewPort.height,this._antialias);
         }
      }
      
      public function get viewPort() : Rectangle
      {
         return this._viewPort;
      }
      
      public function get updateTime() : int
      {
         return this._updateTime;
      }
      
      public function get renderTime() : int
      {
         return this._renderTime;
      }
      
      public function get rendersPerSecond() : int
      {
         return this._rendersPerSecond;
      }
      
      public function get updatesPerSecond() : int
      {
         return this._updatesPerSecond;
      }
      
      public function get frameRate() : Number
      {
         return this._frameRate;
      }
      
      public function set frameRate(value:Number) : void
      {
         this._frameRate = value;
         this._startTime = getTimer();
         this._time = this._startTime;
         this._tick = 1000 / this._frameRate;
      }
      
      private function mouseDownEvent(e:MouseEvent) : void
      {
         if(!this._mouseEnabled || Input3D.eventPhase > EventPhase.AT_TARGET)
         {
            return;
         }
         this._info = null;
         this._last.mesh = null;
         this._last.surface = null;
         this._down = null;
         this.updateMouseEvents();
         if(this._interactive.data.length)
         {
            this._down = this._interactive.data[0].mesh;
         }
         if(this._info)
         {
            this._info.mesh.dispatchEvent(new MouseEvent3D(MouseEvent3D.MOUSE_DOWN,this._info));
         }
      }
      
      private function mouseUpEvent(e:MouseEvent) : void
      {
         if(!this._mouseEnabled || Input3D.eventPhase > EventPhase.AT_TARGET)
         {
            return;
         }
         if(this._interactive.data.length)
         {
            this._interactive.data[0].mesh.dispatchEvent(new MouseEvent3D(MouseEvent3D.MOUSE_UP,this._info));
            if(Boolean(this._down) && this._down == this._interactive.data[0].mesh)
            {
               this._interactive.data[0].mesh.dispatchEvent(new MouseEvent3D(MouseEvent3D.CLICK,this._info));
            }
         }
         this._down = null;
         this.updateMouseEvents();
      }
      
      private function mouseMoveEvent(e:MouseEvent) : void
      {
         if(!this._mouseEnabled || Input3D.eventPhase > EventPhase.AT_TARGET || this._interactive.collisionCount == 0)
         {
            return;
         }
         if(this._info)
         {
            this._last.mesh = this._info.mesh;
            this._last.surface = this._info.surface;
            this._last.normal = this._info.normal;
            this._last.point = this._info.point;
            this._last.poly = this._info.poly;
         }
         else
         {
            this._last.mesh = null;
         }
         this.updateMouseEvents();
      }
      
      public function updateMouseEvents() : void
      {
         if(Boolean(this._viewPort) && Boolean(this._viewPort.contains(Input3D.mouseX,Input3D.mouseY)) && this._interactive.test(Input3D.mouseX,Input3D.mouseY,true,this.ignoreInvisibleUnderMouse))
         {
            this._info = this._interactive.data[0];
            this._info.mesh.dispatchEvent(new MouseEvent3D(MouseEvent3D.MOUSE_MOVE,this._info));
            if(Boolean(this._last.mesh) && this._last.mesh != this._info.mesh)
            {
               this._last.mesh.dispatchEvent(new MouseEvent3D(MouseEvent3D.MOUSE_OUT,this._last));
            }
            if(this._last.mesh != this._info.mesh)
            {
               this._info.mesh.dispatchEvent(new MouseEvent3D(MouseEvent3D.MOUSE_OVER,this._info));
            }
         }
         else
         {
            this._info = null;
            if(this._last.mesh)
            {
               this._last.mesh.dispatchEvent(new MouseEvent3D(MouseEvent3D.MOUSE_OUT,this._last));
            }
         }
         if(Boolean(this._info) && this._info.mesh.useHandCursor)
         {
            if(!this._lastCursor)
            {
               this._lastCursor = Mouse.cursor;
            }
            Mouse.cursor = MouseCursor.BUTTON;
         }
         else if(this._lastCursor)
         {
            Mouse.cursor = this._lastCursor;
            this._lastCursor = null;
         }
      }
      
      private function mouseWheelEvent(e:MouseEvent) : void
      {
         if(!this._mouseEnabled || Input3D.eventPhase > EventPhase.AT_TARGET)
         {
            return;
         }
         if(this._interactive.data.length)
         {
            this._interactive.data[0].mesh.dispatchEvent(new MouseEvent3D(MouseEvent3D.MOUSE_WHEEL,this._info));
         }
      }
      
      public function get mouseEnabled() : Boolean
      {
         return this._mouseEnabled;
      }
      
      public function set mouseEnabled(value:Boolean) : void
      {
         this._mouseEnabled = value;
         if(this._mouseEnabled == false)
         {
            this._last.mesh = null;
            this._info = null;
            this._down = null;
         }
      }
      
      override public function get scene() : Scene3D
      {
         return this;
      }
      
      public function get enableUpdateAndRender() : Boolean
      {
         return this._enableUpdateAndRender;
      }
      
      public function set enableUpdateAndRender(value:Boolean) : void
      {
         this._enableUpdateAndRender = value;
         if(value && Boolean(this._context))
         {
            this._container.addEventListener(Event.ENTER_FRAME,this.enterFrameEvent,false,0,true);
         }
         else
         {
            this._container.removeEventListener(Event.ENTER_FRAME,this.enterFrameEvent);
         }
         if(value)
         {
            this.frameRate = this._frameRate;
            this._frameCount = 0;
         }
      }
      
      public function set showMenu(value:Boolean) : void
      {
         this._showMenu = value;
      }
      
      public function set showLogo(value:Boolean) : void
      {
         if(Capabilities.isDebugger == false && false)
         {
            value = true;
         }
         this._showLogo = value;
      }
      
      public function get stageIndex() : int
      {
         return this._stageIndex;
      }
      
      public function getPointScreenCoords(point:Vector3D, out:Vector3D = null) : Vector3D
      {
         if(!out)
         {
            out = new Vector3D();
         }
         var t:Vector3D = this.camera.viewProjection.transformVector(point);
         var w2:Number = this.viewPort.width * 0.5;
         var h2:Number = this.viewPort.height * 0.5;
         out.x = t.x / t.w * w2 + w2 + this.viewPort.x;
         out.y = -t.y / t.w * h2 + h2 + this.viewPort.y;
         out.z = t.z;
         out.w = t.w;
         return out;
      }
      
      override public function hide() : void
      {
         visible = false;
         this._stage3D.visible = false;
      }
      
      override public function show() : void
      {
         visible = true;
         this._stage3D.visible = true;
      }
      
      public function get autoResize() : Boolean
      {
         return this._autoResize;
      }
      
      public function set autoResize(value:Boolean) : void
      {
         this._autoResize = value;
         if(this._stage)
         {
            if(value)
            {
               this._stage.align = "tl";
               this._stage.scaleMode = "noScale";
               this._stage.addEventListener(Event.RESIZE,this.resizeStageEvent,false,0,true);
            }
            else
            {
               this._stage.removeEventListener(Event.RESIZE,this.resizeStageEvent);
            }
         }
      }
      
      private function resizeStageEvent(e:Event) : void
      {
         if(this._stage)
         {
            this.setViewport(0,0,this._stage.stageWidth,this._stage.stageHeight);
         }
      }
      
      private function sortByPriorityDesc(data:Vector.<Pivot3D>, left:int, right:int) : void
      {
         var i:int = 0;
         var j:* = 0;
         var e:* = 0;
         var priority:int = 0;
         var pivot:Pivot3D = null;
         var temp:Pivot3D = null;
         if(right - left < 20)
         {
            i = left + 1;
            right++;
            while(i < right)
            {
               pivot = data[i];
               j = int(i - 1);
               e = i;
               priority = pivot.priority;
               while(j >= left && data[j].priority > priority)
               {
                  var _loc10_:Number;
                  data[_loc10_ = e--] = data[j--];
               }
               data[e] = pivot;
               i++;
            }
         }
         else
         {
            i = left;
            j = right;
            pivot = data[left + right >>> 1];
            priority = pivot.priority;
            while(i <= j)
            {
               while(data[j].priority > priority)
               {
                  j--;
               }
               while(data[i].priority < priority)
               {
                  i++;
               }
               if(i <= j)
               {
                  temp = data[i];
                  data[i] = data[j];
                  i++;
                  data[j] = temp;
                  j--;
               }
            }
            if(left < j)
            {
               this.sortByPriorityDesc(data,left,j);
            }
            if(i < right)
            {
               this.sortByPriorityDesc(data,i,right);
            }
         }
      }
      
      private function sortByPriorityAsc(data:Vector.<Pivot3D>, left:int, right:int) : void
      {
         var i:int = 0;
         var j:* = 0;
         var e:* = 0;
         var priority:int = 0;
         var pivot:Pivot3D = null;
         var temp:Pivot3D = null;
         if(right - left < 20)
         {
            i = left + 1;
            right++;
            while(i < right)
            {
               pivot = data[i];
               j = int(i - 1);
               e = i;
               priority = pivot.priority;
               while(j >= left && data[j].priority < priority)
               {
                  var _loc10_:Number;
                  data[_loc10_ = e--] = data[j--];
               }
               data[e] = pivot;
               i++;
            }
         }
         else
         {
            i = left;
            j = right;
            pivot = data[left + right >>> 1];
            priority = pivot.priority;
            while(i <= j)
            {
               while(data[j].priority < priority)
               {
                  j--;
               }
               while(data[i].priority > priority)
               {
                  i++;
               }
               if(i <= j)
               {
                  temp = data[i];
                  data[i] = data[j];
                  i++;
                  data[j] = temp;
                  j--;
               }
            }
            if(left < j)
            {
               this.sortByPriorityAsc(data,left,j);
            }
            if(i < right)
            {
               this.sortByPriorityAsc(data,i,right);
            }
         }
      }
      
      public function get renderList() : Vector.<Pivot3D>
      {
         return this._renderList;
      }
      
      public function get updateList() : Vector.<Pivot3D>
      {
         return this._updateList;
      }
      
      public function removeFromScene(pivot:Pivot3D, update:Boolean, render:Boolean, interactive:Boolean, collider:Boolean = false) : void
      {
         var i:int = 0;
         var l:LayerSort = null;
         if(update && Boolean(this._updateList.length))
         {
            i = int(this._updateStaticIndex[pivot]);
            if(this._updateList[i] == pivot)
            {
               this._updateList[i] = this._updateList[this._updateList.length - 1];
               this._updateStaticIndex[this._updateList[i]] = i;
               --this._updateList.length;
               --this._updateLength;
               --this._updateIndex;
               if(this._updateIndex < 0)
               {
                  this._updateIndex = 0;
               }
               delete this._updateStaticIndex[pivot];
            }
         }
         if(render)
         {
            i = this._renderList.indexOf(pivot);
            if(i != -1)
            {
               this._renderList.splice(i,1);
               --this._renderLength;
               --this._renderIndex;
               if(this._renderIndex < 0)
               {
                  this._renderIndex = 0;
               }
               for each(l in this._layers)
               {
                  if(l.active)
                  {
                     if(pivot.layer <= l.layer)
                     {
                        --l.right;
                     }
                     if(pivot.layer < l.layer)
                     {
                        --l.left;
                     }
                     if(l.right - l.left < 0)
                     {
                        l.active = false;
                     }
                  }
               }
            }
         }
         if(interactive)
         {
            this._interactive.removeCollisionWith(pivot,false);
         }
         if(collider)
         {
            this.physics.removeCollider(pivot.collider);
         }
         if(pivot is Light3D)
         {
            i = this._lights.indexOf(pivot as Light3D);
            if(i >= 0)
            {
               this._lights.splice(i,1);
            }
         }
      }
      
      public function insertIntoScene(pivot:Pivot3D, update:Boolean, render:Boolean, interactive:Boolean, collider:Boolean = false) : void
      {
         var middle:int = 0;
         var left:int = 0;
         var right:int = 0;
         var value:int = 0;
         var l:LayerSort = null;
         if(pivot.lock)
         {
            return;
         }
         if(update)
         {
            if(this._updateStaticIndex[pivot] == null)
            {
               this._updateStaticIndex[pivot] = this._updateList.length;
               this._updateList[this._updateList.length] = pivot;
            }
         }
         if(render)
         {
            left = 0;
            right = int(this._renderList.length);
            value = pivot.layer;
            while(left < right)
            {
               middle = left + right >>> 1;
               if(this._renderList[middle].layer == value)
               {
                  break;
               }
               if(value > this._renderList[middle].layer)
               {
                  left = ++middle;
               }
               else
               {
                  right = middle;
               }
            }
            this._renderList.splice(middle,0,pivot);
            for each(l in this._layers)
            {
               if(!l.active && pivot.layer == l.layer)
               {
                  l.active = true;
                  l.left = middle;
                  l.right = middle;
               }
               else if(l.active)
               {
                  if(pivot.layer <= l.layer)
                  {
                     ++l.right;
                  }
                  if(pivot.layer < l.layer)
                  {
                     ++l.left;
                  }
               }
            }
         }
         if(interactive)
         {
            this._interactive.addCollisionWith(pivot,false);
            this.updateMouseEvents();
         }
         if(collider)
         {
            this.physics.addCollider(pivot.collider);
         }
         if(pivot is Light3D && this._lights.indexOf(pivot as Light3D) == -1)
         {
            this._lights.push(pivot as Light3D);
         }
      }
      
      public function drawLayer(layer:int, material:Material3D = null) : void
      {
         var list:Vector.<Pivot3D> = null;
         var left:* = 0;
         var right:int = 0;
         var p:Pivot3D = null;
         var v:Boolean = false;
         var l:LayerSort = this.getLayer(layer);
         if(Boolean(l) && l.active)
         {
            list = this._renderList;
            left = l.left;
            right = l.right;
            while(left <= right)
            {
               p = list[left++];
               v = p.visible;
               p.visible = true;
               p.draw(false,material);
               p.visible = v;
            }
         }
      }
      
      public function hideLayer(layer:int) : void
      {
         var list:Vector.<Pivot3D> = null;
         var left:* = 0;
         var right:int = 0;
         var l:LayerSort = this.getLayer(layer);
         if(Boolean(l) && l.active)
         {
            list = this._renderList;
            left = l.left;
            right = l.right;
            while(left <= right)
            {
               list[left++].visible = false;
            }
         }
      }
      
      public function showLayer(layer:int) : void
      {
         var list:Vector.<Pivot3D> = null;
         var left:* = 0;
         var right:int = 0;
         var l:LayerSort = this.getLayer(layer);
         if(Boolean(l) && l.active)
         {
            list = this._renderList;
            left = l.left;
            right = l.right;
            while(left <= right)
            {
               list[left++].visible = true;
            }
         }
      }
      
      private function getLayer(layer:int) : LayerSort
      {
         var l:LayerSort = null;
         var middle:int = 0;
         var left:int = 0;
         var right:* = 0;
         var temp:int = 0;
         if(!this._layers)
         {
            this._layers = new Vector.<LayerSort>();
         }
         for(var i:* = int(this._layers.length - 1); i > 0; i--)
         {
            if(this._layers[i].layer == layer)
            {
               return this._layers[i];
            }
         }
         l = new LayerSort(layer,0,0,SORT_NONE);
         this._layers.push(l);
         var length:int = int(this._renderList.length);
         left = 0;
         right = length;
         while(left < right)
         {
            temp = this._renderList[middle = left + right >> 1].layer;
            if(layer > temp)
            {
               left = ++middle;
            }
            else
            {
               if(layer >= temp)
               {
                  break;
               }
               right = --middle;
            }
         }
         if(middle == length || this._renderList[middle].layer != layer)
         {
            return l;
         }
         if(right == length)
         {
            right--;
         }
         while(this._renderList[right].layer != layer)
         {
            right--;
         }
         while(this._renderList[left].layer != layer)
         {
            left++;
         }
         l.left = left;
         l.right = right;
         l.active = true;
         return l;
      }
      
      public function setLayerSortMode(layer:int, mode:int = 2) : void
      {
         var l:LayerSort = this.getLayer(layer);
         l.mode = mode;
      }
      
      public function get profile() : String
      {
         return this._profile;
      }
      
      public function set profile(value:String) : void
      {
         this._profile = value;
      }
      
      public function get targetTexture() : Texture3D
      {
         return this._targetTexture;
      }
      
      public function set targetTexture(value:Texture3D) : void
      {
         var point:Point = null;
         var rect:Rectangle = null;
         if(value == this._targetTexture)
         {
            return;
         }
         this._targetTexture = value;
         FLSLMaterial.semantics["TARGET_TEXTURE"].value = value;
         if(value)
         {
            value.mipMode = Texture3D.MIP_NONE;
            point = value.request as Point;
            rect = value.request as Rectangle;
            if(!point && !rect)
            {
               throw new Error("Target texture should be a dynamic texture.");
            }
            if(!value.optimizeForRenderToTexture)
            {
               throw new Error("Target texture should have the optimizeForRenderToTexture parameter set to true.");
            }
         }
         else if(this._secondTargetTexture)
         {
            this._secondTargetTexture.dispose();
            this._secondTargetTexture = null;
         }
      }
      
      public function get context() : Context3D
      {
         return this._stage3D ? this._stage3D.context3D : null;
      }
      
      public function freeMemory() : void
      {
         while(this.scene.textures.length)
         {
            this.scene.textures[0].download();
         }
         while(this.scene.materials.length)
         {
            this.scene.materials[0].download();
         }
         while(this.scene.surfaces.length)
         {
            this.scene.surfaces[0].download();
         }
         this.scene.textures.length = 0;
         this.scene.materials.length = 0;
         this.scene.surfaces.length = 0;
         this.scene.upload(this);
      }
      
      public function registerClass(... rest) : void
      {
      }
   }
}

class LayerSort
{
   
   public var layer:int;
   
   public var left:int;
   
   public var right:int;
   
   public var mode:int;
   
   public var active:Boolean;
   
   public function LayerSort(layer:int, left:int, right:int, mode:int)
   {
      super();
      this.layer = layer;
      this.left = left;
      this.right = right;
      this.mode = mode;
      this.active = false;
   }
}
