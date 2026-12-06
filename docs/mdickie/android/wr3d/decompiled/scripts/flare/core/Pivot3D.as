package flare.core
{
   import flare.basic.*;
   import flare.materials.*;
   import flare.modifiers.*;
   import flare.physics.colliders.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.display3D.*;
   import flash.events.*;
   import flash.geom.*;
   import flash.utils.*;
   
   public class Pivot3D extends EventDispatcher
   {
      
      private static var _dragTarget:Pivot3D;
      
      private static var _dragStartPos:Vector3D;
      
      private static var _dragStartDir:Vector3D;
      
      private static var _dragOffset:Vector3D;
      
      public static const ADDED_EVENT:String = "added";
      
      public static const REMOVED_EVENT:String = "removed";
      
      public static const ADDED_TO_SCENE_EVENT:String = "addedToScene";
      
      public static const REMOVED_FROM_SCENE_EVENT:String = "removedFromScene";
      
      public static const ANIMATION_COMPLETE_EVENT:String = "animationComplete";
      
      public static const UNLOAD_EVENT:String = "unload";
      
      public static const ENTER_FRAME_EVENT:String = "enterFrame";
      
      public static const EXIT_FRAME_EVENT:String = "exitFrame";
      
      public static const ENTER_DRAW_EVENT:String = "enterDraw";
      
      public static const EXIT_DRAW_EVENT:String = "exitDraw";
      
      public static const UPDATE_TRANSFORM_EVENT:String = "updateTransform";
      
      public static const ENTER_DRAG_EVENT:String = "enterDrag";
      
      public static const EXIT_DRAG_EVENT:String = "exitDrag";
      
      internal static const ENTER_FRAME_FLAG:int = 1;
      
      internal static const EXIT_FRAME_FLAG:int = 1 << 1;
      
      internal static const ENTER_DRAW_FLAG:int = 1 << 2;
      
      internal static const EXIT_DRAW_FLAG:int = 1 << 3;
      
      internal static const UPDATE_TRANSFORM_FLAG:int = 1 << 4;
      
      internal static const ANIMATION_COMPLETE_FLAG:int = 1 << 5;
      
      internal static const _enterDrawEvent:Event = new Event(ENTER_DRAW_EVENT);
      
      internal static const _exitDrawEvent:Event = new Event(EXIT_DRAW_EVENT);
      
      internal static const _enterFrameEvent:Event = new Event(ENTER_FRAME_EVENT);
      
      internal static const _exitFrameEvent:Event = new Event(EXIT_FRAME_EVENT);
      
      internal static const _updateTransformEvent:Event = new Event(UPDATE_TRANSFORM_EVENT);
      
      internal static const _animationCompleteEvent:Event = new Event(ANIMATION_COMPLETE_EVENT);
      
      private static var _temp0:Vector3D = new Vector3D();
      
      private static var _temp1:Vector3D = new Vector3D();
      
      private static var _temp2:Vector3D = new Vector3D();
      
      public static const ANIMATION_SMOOTH_NONE:int = 0;
      
      public static const ANIMATION_SMOOTH_NORMAL:int = 1;
      
      public static const ANIMATION_SMOOTH_BEST:int = 2;
      
      public static const ANIMATION_LOOP_MODE:int = 0;
      
      public static const ANIMATION_PING_PONG_MODE:int = 1;
      
      public static const ANIMATION_STOP_MODE:int = 2;
      
      public static const SORT_NONE:int = 0;
      
      public static const SORT_CENTER:int = 1;
      
      public static const SORT_NEAR:int = 2;
      
      public static const SORT_FAR:int = 4;
      
      public var transform:Matrix3D = new Matrix3D();
      
      public var name:String;
      
      public var userData:Object;
      
      public var labels:Object = {};
      
      public var dirty:Boolean = true;
      
      public var priority:int = 0;
      
      public var layer:int = 0;
      
      public var receiveShadows:Boolean = true;
      
      public var castShadows:Boolean = true;
      
      private var _lock:Boolean = false;
      
      private var _vector:Vector3D;
      
      private var _children:Vector.<Pivot3D> = new Vector.<Pivot3D>();
      
      private var _invGlobal:Matrix3D = new Matrix3D();
      
      private var _parent:Pivot3D;
      
      internal var _scene:Scene3D;
      
      internal var _inScene:Boolean;
      
      internal var _sortMode:int = 1;
      
      internal var _eventFlags:uint;
      
      internal var _world:Matrix3D = new Matrix3D();
      
      internal var _dirtyInv:Boolean = true;
      
      public var components:Vector.<IComponent>;
      
      public var frames:Vector.<Frame3D>;
      
      public var animationEnabled:Boolean = true;
      
      public var animationSmoothMode:int = 2;
      
      public var blendValue:Number = 1;
      
      public var lastBlendFrame:Matrix3D;
      
      public var animationMode:int = 0;
      
      private var _blendFrames:Number = 0;
      
      private var _from:Number = 0;
      
      private var _to:Number = 0;
      
      private var _currentFrame:Number = 0;
      
      private var _currentLabel:Label3D;
      
      private var _frameSpeed:Number = 1;
      
      private var _isPlaying:Boolean = false;
      
      private var _lastFrame:Number;
      
      public var visible:Boolean = true;
      
      private var _updatable:Boolean = false;
      
      private var _collider:Collider;
      
      public function Pivot3D(name:String = "")
      {
         super();
         this.name = name;
      }
      
      public function upload(scene:Scene3D, includeChildren:Boolean = true) : void
      {
         var c:Pivot3D = null;
         this._scene = scene;
         if(includeChildren)
         {
            for each(c in this._children)
            {
               c.upload(scene,includeChildren);
            }
         }
      }
      
      public function download(includeChildren:Boolean = true) : void
      {
         var c:Pivot3D = null;
         this._scene = null;
         if(includeChildren)
         {
            for each(c in this._children)
            {
               c.download(includeChildren);
            }
         }
      }
      
      public function copyFrom(pivot:Pivot3D) : void
      {
         var t:Frame3D = null;
         var i:int = 0;
         this.transform.copyFrom(pivot.transform);
         this.userData = pivot.userData;
         this.visible = pivot.visible;
         this.animationEnabled = pivot.animationEnabled;
         this.frameSpeed = pivot.frameSpeed;
         this.frames = pivot.frames;
         this.labels = pivot.labels;
         this.layer = pivot.layer;
         this.lock = pivot.lock;
         if(pivot.collider)
         {
            this.collider = pivot.collider.clone();
         }
         if(Boolean(this.frames) && Boolean(this.frames.length) && this.frames[0].type == Frame3D.TYPE_NULL)
         {
            this.frames = this.frames.concat();
            t = new Frame3D(this.transform.rawData,Frame3D.TYPE_NULL);
            for(i = 0; i < this.frames.length; i++)
            {
               this.frames[i] = t;
            }
            this.transform = t;
         }
      }
      
      public function clone() : Pivot3D
      {
         var c:Pivot3D = null;
         var n:Pivot3D = new Pivot3D(this.name);
         n.copyFrom(this);
         for each(c in this.children)
         {
            if(!c.lock)
            {
               n.addChild(c.clone());
            }
         }
         return n;
      }
      
      public function dispose() : void
      {
         var c:int = 0;
         if(this._invGlobal == null)
         {
            throw new Error("Object already disposed! - " + this.name);
         }
         this.stopDrag();
         dispatchEvent(new Event(UNLOAD_EVENT));
         if(this.components)
         {
            while(this.components.length)
            {
               if(!this.removeComponent(this.components[c]))
               {
                  c++;
               }
            }
         }
         var length:int = int(this._children.length);
         var i:int = 0;
         while(i < length)
         {
            this._children[0].dispose();
            i++;
         }
         this.parent = null;
         this.stop();
         this.transform = null;
         this.userData = null;
         this.frames = null;
         this._children = null;
         this._scene = null;
         this._world = null;
         this._invGlobal = null;
         this._vector = null;
      }
      
      public function setPosition(x:Number, y:Number, z:Number, smooth:Number = 1, local:Boolean = true) : void
      {
         _temp0.setTo(x,y,z);
         _temp0.w = 1;
         if(!local && Boolean(this._parent))
         {
            this._parent.globalToLocal(_temp0,_temp0);
         }
         if(smooth == 1)
         {
            this.transform.copyColumnFrom(3,_temp0);
         }
         else
         {
            this.transform.copyColumnTo(3,_temp1);
            _temp1.x += (_temp0.x - _temp1.x) * smooth;
            _temp1.y += (_temp0.y - _temp1.y) * smooth;
            _temp1.z += (_temp0.z - _temp1.z) * smooth;
            this.transform.copyColumnFrom(3,_temp1);
         }
         this.updateTransforms(true);
      }
      
      public function getPosition(local:Boolean = true, out:Vector3D = null) : Vector3D
      {
         if(out == null)
         {
            out = new Vector3D();
         }
         if(local)
         {
            this.transform.copyColumnTo(3,out);
         }
         else
         {
            this.world.copyColumnTo(3,out);
         }
         return out;
      }
      
      public function setScale(x:Number, y:Number, z:Number, smooth:Number = 1) : void
      {
         Matrix3DUtils.setScale(this.transform,x,y,z,smooth);
         this.updateTransforms(true);
      }
      
      public function getScale(local:Boolean = true, out:Vector3D = null) : Vector3D
      {
         return Matrix3DUtils.getScale(local ? this.transform : this.world,out);
      }
      
      public function setRotation(x:Number, y:Number, z:Number) : void
      {
         Matrix3DUtils.setRotation(this.transform,x,y,z);
         this.updateTransforms(true);
      }
      
      public function getRotation(local:Boolean = true, out:Vector3D = null) : Vector3D
      {
         if(out == null)
         {
            out = new Vector3D();
         }
         return Matrix3DUtils.getRotation(local ? this.transform : this.world,out);
      }
      
      public function lookAt(x:Number, y:Number, z:Number, up:Vector3D = null, smooth:Number = 1) : void
      {
         Matrix3DUtils.lookAt(this.transform,x,y,z,up,smooth);
         this.updateTransforms(true);
      }
      
      public function setOrientation(dir:Vector3D, up:Vector3D = null, smooth:Number = 1) : void
      {
         Matrix3DUtils.setOrientation(this.transform,dir,up,smooth);
         this.updateTransforms(true);
      }
      
      public function setNormalOrientation(normal:Vector3D, smooth:Number = 1) : void
      {
         Matrix3DUtils.setNormalOrientation(this.transform,normal,smooth);
         this.updateTransforms(true);
      }
      
      public function rotateX(angle:Number, local:Boolean = true, pivotPoint:Vector3D = null) : void
      {
         this.rotateAxis(angle,local ? this.getRight(true,_temp2) : Vector3D.X_AXIS,pivotPoint);
         this.updateTransforms(true);
      }
      
      public function rotateY(angle:Number, local:Boolean = true, pivotPoint:Vector3D = null) : void
      {
         this.rotateAxis(angle,local ? this.getUp(true,_temp2) : Vector3D.Y_AXIS,pivotPoint);
         this.updateTransforms(true);
      }
      
      public function rotateZ(angle:Number, local:Boolean = true, pivotPoint:Vector3D = null) : void
      {
         this.rotateAxis(angle,local ? this.getDir(true,_temp2) : Vector3D.Z_AXIS,pivotPoint);
         this.updateTransforms(true);
      }
      
      public function rotateAxis(angle:Number, axis:Vector3D, pivotPoint:Vector3D = null) : void
      {
         _temp0.copyFrom(axis);
         _temp0.normalize();
         if(!pivotPoint)
         {
            this.transform.copyColumnTo(3,_temp1);
            this.transform.appendRotation(angle,_temp0,_temp1);
         }
         else
         {
            this.transform.appendRotation(angle,_temp0,pivotPoint);
         }
         this.updateTransforms(true);
      }
      
      public function set scaleX(val:Number) : void
      {
         Matrix3DUtils.scaleX(this.transform,val);
         this.updateTransforms(true);
      }
      
      public function set scaleY(val:Number) : void
      {
         Matrix3DUtils.scaleY(this.transform,val);
         this.updateTransforms(true);
      }
      
      public function set scaleZ(val:Number) : void
      {
         Matrix3DUtils.scaleZ(this.transform,val);
         this.updateTransforms(true);
      }
      
      public function get scaleX() : Number
      {
         return Matrix3DUtils.getRight(this.transform,this._vector).length;
      }
      
      public function get scaleY() : Number
      {
         return Matrix3DUtils.getUp(this.transform,this._vector).length;
      }
      
      public function get scaleZ() : Number
      {
         return Matrix3DUtils.getDir(this.transform,this._vector).length;
      }
      
      public function setTranslation(x:Number = 0, y:Number = 0, z:Number = 0, local:Boolean = true) : void
      {
         Matrix3DUtils.setTranslation(this.transform,x,y,z,local);
         this.updateTransforms(true);
      }
      
      public function translateX(distance:Number, local:Boolean = true) : void
      {
         Matrix3DUtils.translateX(this.transform,distance,local);
         this.updateTransforms(true);
      }
      
      public function translateY(distance:Number, local:Boolean = true) : void
      {
         Matrix3DUtils.translateY(this.transform,distance,local);
         this.updateTransforms(true);
      }
      
      public function translateZ(distance:Number, local:Boolean = true) : void
      {
         Matrix3DUtils.translateZ(this.transform,distance,local);
         this.updateTransforms(true);
      }
      
      public function translateAxis(distance:Number, axis:Vector3D) : void
      {
         Matrix3DUtils.translateAxis(this.transform,distance,axis);
         this.updateTransforms(true);
      }
      
      public function copyTransformFrom(source:Pivot3D, local:Boolean = true) : void
      {
         if(local)
         {
            this.transform.copyFrom(source.transform);
         }
         else
         {
            this.world = source.world;
         }
         this.updateTransforms(true);
      }
      
      public function resetTransforms() : void
      {
         this.transform.identity();
         this.updateTransforms(true);
      }
      
      public function get x() : Number
      {
         this.transform.copyColumnTo(3,_temp0);
         return _temp0.x;
      }
      
      public function set x(val:Number) : void
      {
         this.transform.copyColumnTo(3,_temp0);
         _temp0.x = val;
         this.transform.copyColumnFrom(3,_temp0);
         this.updateTransforms(true);
      }
      
      public function get y() : Number
      {
         this.transform.copyColumnTo(3,_temp0);
         return _temp0.y;
      }
      
      public function set y(val:Number) : void
      {
         this.transform.copyColumnTo(3,_temp0);
         _temp0.y = val;
         this.transform.copyColumnFrom(3,_temp0);
         this.updateTransforms(true);
      }
      
      public function get z() : Number
      {
         this.transform.copyColumnTo(3,_temp0);
         return _temp0.z;
      }
      
      public function set z(val:Number) : void
      {
         this.transform.copyColumnTo(3,_temp0);
         _temp0.z = val;
         this.transform.copyColumnFrom(3,_temp0);
         this.updateTransforms(true);
      }
      
      public function getRight(local:Boolean = true, out:Vector3D = null) : Vector3D
      {
         return Matrix3DUtils.getRight(local ? this.transform : this.world,out);
      }
      
      public function getLeft(local:Boolean = true, out:Vector3D = null) : Vector3D
      {
         return Matrix3DUtils.getLeft(local ? this.transform : this.world,out);
      }
      
      public function getUp(local:Boolean = true, out:Vector3D = null) : Vector3D
      {
         return Matrix3DUtils.getUp(local ? this.transform : this.world,out);
      }
      
      public function getDown(local:Boolean = true, out:Vector3D = null) : Vector3D
      {
         return Matrix3DUtils.getDown(local ? this.transform : this.world,out);
      }
      
      public function getDir(local:Boolean = true, out:Vector3D = null) : Vector3D
      {
         return Matrix3DUtils.getDir(local ? this.transform : this.world,out);
      }
      
      public function getBackward(local:Boolean = true, out:Vector3D = null) : Vector3D
      {
         return Matrix3DUtils.getBackward(local ? this.transform : this.world,out);
      }
      
      public function localToGlobal(point:Vector3D, out:Vector3D = null) : Vector3D
      {
         out ||= new Vector3D();
         Matrix3DUtils.transformVector(this.world,point,out);
         return out;
      }
      
      public function localToGlobalVector(vector:Vector3D, out:Vector3D = null) : Vector3D
      {
         out ||= new Vector3D();
         Matrix3DUtils.deltaTransformVector(this.world,vector,out);
         return out;
      }
      
      public function globalToLocal(point:Vector3D, out:Vector3D = null) : Vector3D
      {
         if(out == null)
         {
            out = new Vector3D();
         }
         Matrix3DUtils.transformVector(this.invWorld,point,out);
         return out;
      }
      
      public function globalToLocalVector(vector:Vector3D, out:Vector3D = null) : Vector3D
      {
         if(out == null)
         {
            out = new Vector3D();
         }
         Matrix3DUtils.deltaTransformVector(this.invWorld,vector,out);
         return out;
      }
      
      public function getScreenCoords(out:Vector3D = null, camera:Camera3D = null, viewPort:Rectangle = null) : Vector3D
      {
         if(!out)
         {
            out = new Vector3D();
         }
         if(!viewPort && !this.scene)
         {
            throw new Error("The object isn\'t in the scene");
         }
         if(!camera)
         {
            camera = Device3D.camera;
         }
         if(!viewPort)
         {
            viewPort = Device3D.scene.viewPort;
         }
         var t:Vector3D = camera.viewProjection.transformVector(this.getPosition(false,out));
         var w2:Number = viewPort.width * 0.5;
         var h2:Number = viewPort.height * 0.5;
         out.x = t.x / t.w * w2 + w2 + viewPort.x;
         out.y = -t.y / t.w * h2 + h2 + viewPort.y;
         out.z = t.z;
         out.w = t.w;
         return out;
      }
      
      public function startDrag(lockCenter:Boolean = false, refPlaneNormal:Vector3D = null) : void
      {
         var pos:Vector3D = null;
         var dir:Vector3D = null;
         if(!this.scene)
         {
            throw new Error("The object isn\'t in the scene");
         }
         if(_dragStartPos)
         {
            return;
         }
         if(Boolean(_dragTarget) && _dragTarget != this)
         {
            _dragTarget.stopDrag();
         }
         _dragOffset = _dragOffset || new Vector3D();
         _dragOffset.setTo(0,0,0);
         _dragStartDir = refPlaneNormal || Device3D.camera.getDir(false);
         _dragStartPos = this.getPosition(false);
         _dragTarget = this;
         if(!lockCenter)
         {
            this.getPosition(false,_dragOffset);
            pos = new Vector3D();
            dir = new Vector3D();
            Device3D.camera.getPointDir(Input3D.mouseX,Input3D.mouseY,dir,pos);
            _dragOffset.decrementBy(this.rayPlanePosition(_dragStartDir,_dragStartPos,pos,dir));
         }
         this.scene.addEventListener(Scene3D.UPDATE_EVENT,this.updateDragEvent,false,0,true);
      }
      
      private function rayPlanePosition(pNormal:Vector3D, pCenter:Vector3D, rFrom:Vector3D, rDir:Vector3D) : Vector3D
      {
         var dist:Number = -(pNormal.dotProduct(rFrom) - pNormal.dotProduct(pCenter)) / pNormal.dotProduct(rDir);
         return new Vector3D(rFrom.x + rDir.x * dist,rFrom.y + rDir.y * dist,rFrom.z + rDir.z * dist);
      }
      
      private function updateDragEvent(e:Event) : void
      {
         if(_dragTarget != this)
         {
            return;
         }
         dispatchEvent(new Event(ENTER_DRAG_EVENT));
         var cam:Camera3D = Device3D.camera;
         var pos:Vector3D = new Vector3D();
         var dir:Vector3D = new Vector3D();
         Device3D.camera.getPointDir(Input3D.mouseX,Input3D.mouseY,dir,pos);
         var p:Vector3D = this.rayPlanePosition(_dragStartDir,_dragStartPos,pos,dir);
         this.setPosition(p.x + _dragOffset.x,p.y + _dragOffset.y,p.z + _dragOffset.z,1,false);
         dispatchEvent(new Event(EXIT_DRAG_EVENT));
      }
      
      public function stopDrag() : void
      {
         if(this.scene)
         {
            this.scene.removeEventListener(Scene3D.UPDATE_EVENT,this.updateDragEvent);
         }
         _dragStartPos = null;
         _dragStartDir = null;
         _dragTarget = null;
      }
      
      public function get world() : Matrix3D
      {
         if(this.dirty)
         {
            this.transform.copyToMatrix3D(this._world);
            if(Boolean(this._parent) && this._parent != this._scene)
            {
               this._world.append(this._parent.world);
            }
            this.dirty = false;
            this._dirtyInv = true;
         }
         return this._world;
      }
      
      public function set world(value:Matrix3D) : void
      {
         this.transform.copyFrom(value);
         if(this.parent)
         {
            this.transform.append(this.parent.invWorld);
         }
         this.updateTransforms(true);
      }
      
      public function get invWorld() : Matrix3D
      {
         if(this._dirtyInv || this.dirty)
         {
            this._invGlobal.copyFrom(this.world);
            this._invGlobal.invert();
            this._dirtyInv = false;
         }
         return this._invGlobal;
      }
      
      public function updateTransforms(includeChildren:Boolean = false) : void
      {
         var l:int = 0;
         var i:int = 0;
         if(!this.dirty && Boolean(this._eventFlags & UPDATE_TRANSFORM_FLAG))
         {
            dispatchEvent(_updateTransformEvent);
         }
         if(includeChildren)
         {
            l = int(this._children.length);
            i = 0;
            while(i < l)
            {
               this._children[i].updateTransforms(includeChildren);
               i++;
            }
         }
         this.dirty = true;
      }
      
      public function get children() : Vector.<Pivot3D>
      {
         return this._children;
      }
      
      public function get parent() : Pivot3D
      {
         return this._parent;
      }
      
      public function set parent(pivot:Pivot3D) : void
      {
         var index:int = 0;
         if(pivot == this._parent)
         {
            return;
         }
         if(this._parent)
         {
            index = this._parent.children.indexOf(this);
            if(index != -1)
            {
               this._parent.children.splice(index,1);
               this.dispatchEvent(new Event(REMOVED_EVENT));
            }
         }
         this._parent = pivot;
         if(pivot)
         {
            pivot.children.push(this);
            this.updateTransforms(true);
            if(this._collider)
            {
               this._collider.parent = pivot.collider;
            }
            this.dispatchEvent(new Event(ADDED_EVENT));
         }
         if(!this._inScene)
         {
            if(pivot)
            {
               if(pivot is Scene3D)
               {
                  this.addedToScene(pivot as Scene3D);
               }
               else if(pivot._inScene)
               {
                  this.addedToScene(pivot.scene);
               }
            }
         }
         else if(!pivot)
         {
            this.removedFromScene();
         }
         else if(!(pivot is Scene3D) && !pivot._inScene)
         {
            this.removedFromScene();
         }
      }
      
      internal function addedToScene(scene:Scene3D) : void
      {
         this._scene = scene;
         this._scene.insertIntoScene(this,this._updatable,this is IDrawable,this._eventFlags >= 64,this.collider ? true : false);
         this._inScene = true;
         dispatchEvent(new Event(ADDED_TO_SCENE_EVENT));
         var length:int = int(this._children.length);
         var i:int = 0;
         while(i < length)
         {
            this._children[i].addedToScene(this._scene);
            i++;
         }
      }
      
      internal function removedFromScene() : void
      {
         this._scene.removeFromScene(this,true,this is IDrawable,true,this.collider ? true : false);
         this._scene = null;
         this._inScene = false;
         dispatchEvent(new Event(REMOVED_FROM_SCENE_EVENT));
         var length:int = int(this._children.length);
         var i:int = 0;
         while(i < length)
         {
            this._children[i].removedFromScene();
            i++;
         }
      }
      
      public function addComponent(component:IComponent) : Boolean
      {
         if(component.added(this))
         {
            if(!this.components)
            {
               this.components = new Vector.<IComponent>();
            }
            this.components.push(component);
            return true;
         }
         return false;
      }
      
      public function removeComponent(component:IComponent) : Boolean
      {
         var i:int = 0;
         if(component.removed())
         {
            i = this.components.indexOf(component);
            if(i != -1)
            {
               this.components.splice(i,1);
               return true;
            }
            return false;
         }
         return false;
      }
      
      public function addChildAt(pivot:Pivot3D, index:int, useGlobalSpace:Boolean = false) : Pivot3D
      {
         this.addChild(pivot,useGlobalSpace);
         this.children.splice(this.children.indexOf(pivot),1);
         this.children.splice(index,0,pivot);
         return pivot;
      }
      
      public function addChild(pivot:Pivot3D, useGlobalSpace:Boolean = false) : Pivot3D
      {
         if(pivot.parent == this)
         {
            return pivot;
         }
         if(!useGlobalSpace)
         {
            pivot.parent = this;
         }
         else
         {
            pivot.world.copyToMatrix3D(pivot.transform);
            Matrix3DUtils.invert(this.world,this._invGlobal);
            pivot.parent = this;
            pivot.transform.append(this._invGlobal);
            pivot.updateTransforms();
         }
         return pivot;
      }
      
      public function removeChild(pivot:Pivot3D) : Pivot3D
      {
         pivot.parent = null;
         return pivot;
      }
      
      public function getChildByName(name:String, startIndex:int = 0, includeChildren:Boolean = true) : Pivot3D
      {
         var child:Pivot3D = null;
         var length:int = int(this._children.length);
         for(var i:int = 0; i < length; i++)
         {
            if(this._children[i].name == name && --startIndex < 0)
            {
               return this._children[i];
            }
         }
         if(includeChildren)
         {
            for(i = 0; i < length; i++)
            {
               child = this._children[i].getChildByName(name,startIndex,includeChildren);
               if(child)
               {
                  return child;
               }
            }
         }
         return null;
      }
      
      public function getChildrenByClass(cl:Class, includeChildren:Boolean = true, out:Vector.<Pivot3D> = null) : Vector.<Pivot3D>
      {
         if(!out)
         {
            out = new Vector.<Pivot3D>();
         }
         var length:int = int(this._children.length);
         for(var i:int = 0; i < length; i++)
         {
            if(this._children[i] is cl)
            {
               out.push(this._children[i]);
            }
            if(includeChildren)
            {
               this._children[i].getChildrenByClass(cl,includeChildren,out);
            }
         }
         return out;
      }
      
      public function addLabel(label:Label3D, includeChildren:Boolean = true) : Label3D
      {
         var child:Pivot3D = null;
         if(includeChildren)
         {
            for each(child in this._children)
            {
               child.addLabel(label,includeChildren);
            }
         }
         this.labels[label.name] = label;
         return label;
      }
      
      public function removeLabel(label:Label3D, includeChildren:Boolean = true) : Label3D
      {
         var child:Pivot3D = null;
         if(includeChildren)
         {
            for each(child in this._children)
            {
               child.removeLabel(label,includeChildren);
            }
         }
         delete this.labels[label.name];
         return label;
      }
      
      public function setAnimationSmooth(mode:int = 1, includeChildren:Boolean = true) : void
      {
         var child:Pivot3D = null;
         this.animationSmoothMode = mode;
         if(includeChildren)
         {
            for each(child in this._children)
            {
               child.setAnimationSmooth(mode,includeChildren);
            }
         }
      }
      
      public function get frameSpeed() : Number
      {
         return this._frameSpeed;
      }
      
      public function set frameSpeed(value:Number) : void
      {
         var child:Pivot3D = null;
         this._frameSpeed = value;
         for each(child in this.children)
         {
            child.frameSpeed = value;
         }
      }
      
      public function get isPlaying() : Boolean
      {
         return this._isPlaying;
      }
      
      public function gotoAndStop(frame:Object, blendFrames:Number = 0, includeChildren:Boolean = true) : void
      {
         var length:int = 0;
         var i:int = 0;
         if(includeChildren)
         {
            length = int(this._children.length);
            i = 0;
            while(i < length)
            {
               this._children[i].gotoAndStop(frame,blendFrames,includeChildren);
               i++;
            }
         }
         if(frame is Label3D)
         {
            this.labels[frame.name] = frame;
            frame = frame.name;
         }
         if(frame is String && !this.labels[frame])
         {
            return;
         }
         if(blendFrames == 0)
         {
            this.stop();
            this.currentFrame = frame is String ? Number(this.labels[frame].from) : frame as Number;
         }
         else
         {
            if(!this.frames || !this.scene)
            {
               return;
            }
            if(this is Mesh3D && Mesh3D(this).modifier is SkinModifier)
            {
               SkinModifier(Mesh3D(this).modifier).setBlendingState(this as Mesh3D);
            }
            if(!this.lastBlendFrame)
            {
               this.lastBlendFrame = new Matrix3D();
            }
            this.lastBlendFrame.copyFrom(this.transform);
            this.animationMode = ANIMATION_STOP_MODE;
            this.blendValue = 0;
            this.updatable = true;
            if(!this._currentLabel)
            {
               this._from = 0;
               this._to = this.frames.length;
            }
            this._blendFrames = blendFrames;
            this.currentFrame = frame is String ? Number(this.labels[frame].from) : frame as Number;
            this._isPlaying = false;
         }
      }
      
      public function gotoAndPlay(frame:Object, blendFrames:Number = 0, animationMode:int = 0, includeChildren:Boolean = true) : void
      {
         var length:int = 0;
         var i:int = 0;
         if(includeChildren)
         {
            length = int(this._children.length);
            i = 0;
            while(i < length)
            {
               this._children[i].gotoAndPlay(frame,blendFrames,animationMode,includeChildren);
               i++;
            }
         }
         if(frame is String && !this.labels[frame])
         {
            return;
         }
         if(!this.frames || !this.scene)
         {
            return;
         }
         if(frame is Label3D)
         {
            this._frameSpeed = frame.frameSpeed;
            this.labels[frame.name] = frame;
            frame = frame.name;
         }
         if(blendFrames > 0)
         {
            if(this is Mesh3D && Mesh3D(this).modifier is SkinModifier)
            {
               SkinModifier(Mesh3D(this).modifier).setBlendingState(this as Mesh3D);
            }
            this.blendValue = 0;
            if(!this.lastBlendFrame)
            {
               this.lastBlendFrame = new Matrix3D();
            }
            this.lastBlendFrame.copyFrom(this.transform);
         }
         else
         {
            this.blendValue = 1;
         }
         this.updatable = true;
         this.animationMode = animationMode;
         this._blendFrames = blendFrames;
         if(frame is String)
         {
            this._currentLabel = this.labels[frame];
            if(!this._currentLabel)
            {
               throw new Error("Label \'" + frame + "\' not found.");
            }
            this._from = this._currentLabel.from;
            this._to = this._currentLabel.to;
            this.currentFrame = this._from;
         }
         else
         {
            this._currentLabel = null;
            this._from = 0;
            this._to = this.frames.length;
            this.currentFrame = frame as Number;
         }
         this._isPlaying = true;
      }
      
      public function setAnimationLabel(label:Object, animationMode:int = 0, includeChildren:Boolean = true) : void
      {
         var length:int = 0;
         var i:int = 0;
         if(includeChildren)
         {
            length = int(this._children.length);
            i = 0;
            while(i < length)
            {
               this._children[i].setAnimationLabel(label,animationMode);
               i++;
            }
         }
         if(label is String && !this.labels[label])
         {
            return;
         }
         this.animationMode = animationMode;
         if(label is Label3D)
         {
            this._frameSpeed = label.frameSpeed;
            this.labels[label.name] = label;
            label = label.name;
         }
         if(label is String)
         {
            this._currentLabel = this.labels[label];
            if(!this._currentLabel)
            {
               throw new Error("Label \'" + label + "\' not found.");
            }
            this._from = this._currentLabel.from;
            this._to = this._currentLabel.to;
            this.currentFrame = this._from;
         }
         else
         {
            this._currentLabel = null;
            this._from = 0;
            this._to = this.frames.length;
            this.currentFrame = label as Number;
         }
      }
      
      public function get currentFrame() : Number
      {
         return this._currentFrame;
      }
      
      public function set currentFrame(frame:Number) : void
      {
         var f:Frame3D = null;
         var i:int = 0;
         var l:int = 0;
         var t:int = 0;
         if(Boolean(this.frames) && Boolean(this.frames.length))
         {
            if(frame < 0)
            {
               frame = 0;
            }
            if(frame >= this.frames.length)
            {
               frame = this.frames.length - 1;
            }
            this._currentFrame = frame;
            f = this.frames[int(this._currentFrame)];
            i = this._currentFrame;
            if(this._frameSpeed >= 1 && i == this._currentFrame || this.animationSmoothMode == ANIMATION_SMOOTH_NONE)
            {
               this.transform.copyFrom(f);
            }
            else
            {
               l = this._to - this._from;
               t = i + 1 - this._from;
               if(this.animationMode == ANIMATION_LOOP_MODE)
               {
                  t %= l;
               }
               else if(this.animationMode == ANIMATION_STOP_MODE)
               {
                  if(t >= l)
                  {
                     t = l - 1;
                  }
               }
               this.transform.copyFrom(this.frames[i]);
               if(this.animationSmoothMode == ANIMATION_SMOOTH_NORMAL)
               {
                  this.transform.interpolateTo(this.frames[t + this._from],this._currentFrame - i);
               }
               else
               {
                  Matrix3DUtils.interpolateTo(this.transform,this.frames[t + this._from],this._currentFrame - i);
               }
            }
            if(this.blendValue != 1)
            {
               if(this.animationSmoothMode == ANIMATION_SMOOTH_NORMAL)
               {
                  this.transform.interpolateTo(this.lastBlendFrame,1 - this.blendValue);
               }
               else
               {
                  Matrix3DUtils.interpolateTo(this.transform,this.lastBlendFrame,1 - this.blendValue);
               }
            }
            if(f.callback != null && frame != this._lastFrame)
            {
               f.callback();
            }
            if(this._lastFrame != frame)
            {
               this.updateTransforms(true);
            }
            this._lastFrame = frame;
         }
      }
      
      public function addFrameScript(frame:int, callback:Function) : void
      {
         if(Boolean(this.frames) && frame < this.frames.length)
         {
            this.frames[frame] = this.frames[frame].clone() as Frame3D;
            this.frames[frame].callback = callback;
         }
      }
      
      public function play(animationMode:int = 0, includeChildren:Boolean = true, resetAnimation:Boolean = true) : void
      {
         var length:int = 0;
         var i:int = 0;
         if(includeChildren)
         {
            length = int(this._children.length);
            i = 0;
            while(i < length)
            {
               this._children[i].play(animationMode,includeChildren,resetAnimation);
               i++;
            }
         }
         if(!this.frames || !this.scene)
         {
            return;
         }
         this.updatable = true;
         this.animationMode = animationMode;
         if(resetAnimation)
         {
            this._from = 0;
            this._to = this.frames.length;
            this._currentLabel = null;
         }
         this._isPlaying = true;
      }
      
      public function stop(includeChildren:Boolean = true) : void
      {
         var length:int = 0;
         var i:int = 0;
         if(includeChildren)
         {
            length = int(this._children.length);
            i = 0;
            while(i < length)
            {
               this._children[i].stop(includeChildren);
               i++;
            }
         }
         this._isPlaying = false;
      }
      
      public function prevFrame() : void
      {
         if(this._frameSpeed > 0)
         {
            this.nextFrame();
            return;
         }
         this._currentFrame += this._frameSpeed;
         var animComplete:Boolean = false;
         if(this._currentFrame < this._from)
         {
            if(this.animationMode == ANIMATION_LOOP_MODE)
            {
               if(this._eventFlags & ANIMATION_COMPLETE_FLAG)
               {
                  animComplete = true;
               }
               this._currentFrame += this._to - this._from;
            }
            else if(this.animationMode == ANIMATION_STOP_MODE)
            {
               if(this._eventFlags & ANIMATION_COMPLETE_FLAG)
               {
                  animComplete = true;
               }
               this._currentFrame = this._from;
               this.stop();
            }
            else
            {
               if(this._eventFlags & ANIMATION_COMPLETE_FLAG)
               {
                  animComplete = true;
               }
               this._currentFrame -= this._frameSpeed;
               this._frameSpeed = -this._frameSpeed;
            }
         }
         this.currentFrame = this._currentFrame;
         if(animComplete)
         {
            setTimeout(dispatchEvent,1,_animationCompleteEvent);
         }
      }
      
      public function nextFrame() : void
      {
         if(this._frameSpeed < 0)
         {
            this.prevFrame();
            return;
         }
         this._currentFrame += this._frameSpeed;
         var animComplete:Boolean = false;
         if(this._currentFrame >= this._to)
         {
            if(this.animationMode == ANIMATION_LOOP_MODE)
            {
               if(this._eventFlags & ANIMATION_COMPLETE_FLAG)
               {
                  animComplete = true;
               }
               this._currentFrame -= this._to - this._from;
            }
            else if(this.animationMode == ANIMATION_STOP_MODE)
            {
               if(this._eventFlags & ANIMATION_COMPLETE_FLAG)
               {
                  animComplete = true;
               }
               this._currentFrame = this._to;
               this.stop();
            }
            else
            {
               if(this._eventFlags & ANIMATION_COMPLETE_FLAG)
               {
                  animComplete = true;
               }
               this._currentFrame -= this._frameSpeed;
               this._frameSpeed = -this._frameSpeed;
            }
         }
         this.currentFrame = this._currentFrame;
         if(animComplete)
         {
            setTimeout(dispatchEvent,1,_animationCompleteEvent);
         }
      }
      
      public function update() : void
      {
         if(this._eventFlags & ENTER_FRAME_FLAG)
         {
            dispatchEvent(_enterFrameEvent);
         }
         if(this._isPlaying)
         {
            if(this._blendFrames > 0)
            {
               this.blendValue += 1 / this._blendFrames;
               if(this.blendValue >= 1)
               {
                  this._blendFrames = 0;
                  this.blendValue = 1;
               }
            }
            this.nextFrame();
         }
         else if(this._blendFrames > 0)
         {
            this.blendValue += 1 / this._blendFrames;
            if(this.blendValue >= 1)
            {
               this._blendFrames = 0;
               this.blendValue = 1;
               this.stop();
            }
            if(Boolean(this.frames) && Boolean(this.frames.length))
            {
               Matrix3DUtils.interpolateTo(this.transform,this.frames[int(this._currentFrame)],this.blendValue);
               this.updateTransforms(true);
            }
         }
         if(this._eventFlags & EXIT_FRAME_FLAG)
         {
            dispatchEvent(_exitFrameEvent);
         }
      }
      
      public function show() : void
      {
         this.visible = true;
         var length:int = int(this._children.length);
         var i:int = 0;
         while(i < length)
         {
            this._children[i].show();
            i++;
         }
      }
      
      public function hide() : void
      {
         this.visible = false;
         var length:int = int(this._children.length);
         var i:int = 0;
         while(i < length)
         {
            this._children[i].hide();
            i++;
         }
      }
      
      public function get scene() : Scene3D
      {
         return this._scene;
      }
      
      public function setMaterial(material:Material3D, includeChildren:Boolean = true) : void
      {
         var length:int = 0;
         var i:int = 0;
         if(includeChildren)
         {
            length = int(this._children.length);
            i = 0;
            while(i < length)
            {
               this._children[i].setMaterial(material,includeChildren);
               i++;
            }
         }
      }
      
      public function setShadowsProperties(cast:Boolean = false, receive:Boolean = false, includeChildren:Boolean = true) : void
      {
         var length:int = 0;
         var i:int = 0;
         this.castShadows = cast;
         this.receiveShadows = receive;
         if(includeChildren)
         {
            length = int(this._children.length);
            for(i = 0; i < length; i++)
            {
               this._children[i].setShadowsProperties(cast,receive,includeChildren);
            }
         }
      }
      
      public function draw(includeChildren:Boolean = true, material:Material3D = null) : void
      {
         var length:int = 0;
         var i:int = 0;
         if(this._eventFlags & ENTER_DRAW_FLAG)
         {
            dispatchEvent(_enterDrawEvent);
         }
         if(includeChildren)
         {
            length = int(this._children.length);
            i = 0;
            while(i < length)
            {
               this._children[i].draw(includeChildren,material);
               i++;
            }
         }
         if(this._eventFlags & EXIT_DRAW_FLAG)
         {
            dispatchEvent(_exitDrawEvent);
         }
      }
      
      public function get sortMode() : int
      {
         return this._sortMode;
      }
      
      public function set sortMode(value:int) : void
      {
         this._sortMode = value;
      }
      
      public function get inView() : Boolean
      {
         return true;
      }
      
      public function setLayer(value:int, includeChildren:Boolean = true) : void
      {
         var length:int = 0;
         var i:int = 0;
         if(Boolean(this.scene) && value != this.layer)
         {
            this.scene.removeFromScene(this,false,this is IDrawable,false);
            this.layer = value;
            this.scene.insertIntoScene(this,false,this is IDrawable,false);
         }
         else
         {
            this.layer = value;
         }
         if(includeChildren)
         {
            length = int(this._children.length);
            i = 0;
            while(i < length)
            {
               this._children[i].setLayer(value,includeChildren);
               i++;
            }
         }
      }
      
      public function forEach(callback:Function, filterClass:Class = null, params:Object = null, includeChildren:Boolean = true) : void
      {
         var c:Pivot3D = null;
         for each(c in this._children)
         {
            if(!filterClass)
            {
               if(params)
               {
                  callback(c,params);
               }
               else
               {
                  callback(c);
               }
            }
            else if(c is filterClass)
            {
               if(params)
               {
                  callback(c,params);
               }
               else
               {
                  callback(c);
               }
            }
            if(includeChildren)
            {
               c.forEach(callback,filterClass,params,includeChildren);
            }
         }
      }
      
      public function getMaterials(includeChildren:Boolean = true, out:Vector.<Material3D> = null) : Vector.<Material3D>
      {
         var length:int = 0;
         var i:int = 0;
         if(!out)
         {
            out = new Vector.<Material3D>();
         }
         if(includeChildren)
         {
            length = int(this._children.length);
            for(i = 0; i < length; i++)
            {
               out = this._children[i].getMaterials(includeChildren,out);
            }
         }
         return out;
      }
      
      public function getTextures(includeChildren:Boolean = true, out:Vector.<Texture3D> = null) : Vector.<Texture3D>
      {
         var length:int = 0;
         var i:int = 0;
         if(!out)
         {
            out = new Vector.<Texture3D>();
         }
         if(includeChildren)
         {
            length = int(this._children.length);
            for(i = 0; i < length; i++)
            {
               out = this._children[i].getTextures(includeChildren,out);
            }
         }
         return out;
      }
      
      public function getMaterialByName(name:String, includeChildren:Boolean = true) : Material3D
      {
         var material:Material3D = null;
         if(!includeChildren)
         {
            return null;
         }
         var length:int = int(this._children.length);
         for(var i:int = 0; i < length; i++)
         {
            material = this._children[i].getMaterialByName(name,includeChildren);
            if(material)
            {
               return material;
            }
         }
         return null;
      }
      
      public function replaceMaterial(source:Material3D, replaceFor:Material3D, includeChildren:Boolean = true) : void
      {
         var length:int = 0;
         var i:int = 0;
         if(source == replaceFor)
         {
            throw new Error("Source and replaceFor parameters are the same instances!");
         }
         if(includeChildren)
         {
            length = int(this._children.length);
            i = 0;
            while(i < length)
            {
               this._children[i].replaceMaterial(source,replaceFor,includeChildren);
               i++;
            }
         }
      }
      
      override public function addEventListener(type:String, listener:Function, useCapture:Boolean = false, priority:int = 0, useWeakReference:Boolean = false) : void
      {
         var prevFlags:uint = this._eventFlags;
         switch(type)
         {
            case ENTER_FRAME_EVENT:
               this._eventFlags |= ENTER_FRAME_FLAG;
               break;
            case EXIT_FRAME_EVENT:
               this._eventFlags |= EXIT_FRAME_FLAG;
               break;
            case ENTER_DRAW_EVENT:
               this._eventFlags |= ENTER_DRAW_FLAG;
               break;
            case EXIT_DRAW_EVENT:
               this._eventFlags |= EXIT_DRAW_FLAG;
               break;
            case UPDATE_TRANSFORM_EVENT:
               this._eventFlags |= UPDATE_TRANSFORM_FLAG;
               break;
            case ANIMATION_COMPLETE_EVENT:
               this._eventFlags |= ANIMATION_COMPLETE_FLAG;
         }
         if(this._eventFlags & 3)
         {
            this.updatable = true;
         }
         super.addEventListener(type,listener,useCapture,priority,useWeakReference);
      }
      
      override public function removeEventListener(type:String, listener:Function, useCapture:Boolean = false) : void
      {
         super.removeEventListener(type,listener,useCapture);
         switch(type)
         {
            case ENTER_FRAME_EVENT:
               if(!hasEventListener(type))
               {
                  this._eventFlags |= ENTER_FRAME_FLAG;
                  this._eventFlags -= ENTER_FRAME_FLAG;
               }
               break;
            case EXIT_FRAME_EVENT:
               if(!hasEventListener(type))
               {
                  this._eventFlags |= EXIT_FRAME_FLAG;
                  this._eventFlags -= EXIT_FRAME_FLAG;
               }
               break;
            case ENTER_DRAW_EVENT:
               if(!hasEventListener(type))
               {
                  this._eventFlags |= ENTER_DRAW_FLAG;
                  this._eventFlags -= ENTER_DRAW_FLAG;
               }
               break;
            case EXIT_DRAW_EVENT:
               if(!hasEventListener(type))
               {
                  this._eventFlags |= EXIT_DRAW_FLAG;
                  this._eventFlags -= EXIT_DRAW_FLAG;
               }
               break;
            case UPDATE_TRANSFORM_EVENT:
               if(!hasEventListener(type))
               {
                  this._eventFlags |= UPDATE_TRANSFORM_FLAG;
                  this._eventFlags -= UPDATE_TRANSFORM_FLAG;
               }
               break;
            case ANIMATION_COMPLETE_EVENT:
               if(!hasEventListener(type))
               {
                  this._eventFlags |= ANIMATION_COMPLETE_FLAG;
                  this._eventFlags -= ANIMATION_COMPLETE_FLAG;
               }
         }
      }
      
      public function get updatable() : Boolean
      {
         return this._updatable;
      }
      
      public function set updatable(value:Boolean) : void
      {
         if(this._lock || value == this._updatable)
         {
            return;
         }
         this._updatable = value;
         if(this.scene)
         {
            this.scene.insertIntoScene(this,true,false,false);
         }
      }
      
      public function get lock() : Boolean
      {
         return this._lock;
      }
      
      public function set lock(value:Boolean) : void
      {
         if(value != this._lock)
         {
            if(this.scene)
            {
               this.scene.removeFromScene(this,true,true,true);
            }
         }
         this._lock = value;
      }
      
      public function get currentLabel() : Label3D
      {
         return this._currentLabel;
      }
      
      public function get collider() : Collider
      {
         return this._collider;
      }
      
      public function set collider(value:Collider) : void
      {
         var parent:Pivot3D = null;
         var p:Pivot3D = null;
         if(value == this._collider)
         {
            return;
         }
         if(this._collider)
         {
            this._scene.removeFromScene(this,false,false,false,true);
         }
         this._collider = value;
         if(value)
         {
            if(this._scene)
            {
               this._scene.insertIntoScene(this,false,false,false,true);
            }
         }
         if(this._collider)
         {
            this._collider.pivot = this;
            parent = this._parent;
            while(parent)
            {
               if(parent.collider)
               {
                  this._collider.parent = parent.collider;
                  break;
               }
               parent = parent.parent;
            }
            for each(p in this._children)
            {
               p.setParentCollider(this._collider);
            }
         }
      }
      
      private function setParentCollider(parent:Collider) : void
      {
         var c:Pivot3D = null;
         if(this._collider)
         {
            this._collider.parent = parent;
         }
         for each(c in this._children)
         {
            c.setParentCollider(parent);
         }
      }
   }
}

