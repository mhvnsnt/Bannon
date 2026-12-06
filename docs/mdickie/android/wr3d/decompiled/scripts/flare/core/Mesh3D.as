package flare.core
{
   import flare.basic.*;
   import flare.events.*;
   import flare.flsl.*;
   import flare.materials.*;
   import flare.modifiers.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.display.*;
   import flash.display3D.*;
   import flash.events.*;
   import flash.geom.*;
   import flash.utils.*;
   
   public class Mesh3D extends Pivot3D implements IDrawable
   {
      
      private static var _modifier:Modifier;
      
      private static var _bScale:Vector3D = new Vector3D();
      
      private static var _bCenter:Vector3D = new Vector3D();
      
      private static var _bRaw:Vector.<Number> = new Vector.<Number>(16,true);
      
      private static const CLICK:int = 1 << 6;
      
      private static const MOUSE_DOWN:int = 1 << 7;
      
      private static const MOUSE_MOVE:int = 1 << 8;
      
      private static const MOUSE_OUT:int = 1 << 9;
      
      private static const MOUSE_OVER:int = 1 << 10;
      
      private static const MOUSE_UP:int = 1 << 11;
      
      private static const MOUSE_WHELL:int = 1 << 12;
      
      public var surfaces:Vector.<Surface3D> = new Vector.<Surface3D>();
      
      public var modifier:Modifier = _modifier;
      
      private var _bounds:Boundings3D;
      
      private var _inView:Boolean = false;
      
      private var _boundsCenter:Vector3D = new Vector3D();
      
      private var _boundsRadius:Number = 1;
      
      private var _updateBoundsScale:Boolean = true;
      
      public var mouseEnabled:Boolean = true;
      
      public var useHandCursor:Boolean = false;
      
      public function Mesh3D(name:String = "")
      {
         super(name);
         if(!_modifier)
         {
            _modifier = new Modifier();
         }
         this.modifier = _modifier;
      }
      
      override public function dispose() : void
      {
         this._bounds = null;
         this.modifier = null;
         for(var i:int = 0; i < this.surfaces.length; i++)
         {
            if(this.surfaces[i])
            {
               if(this.surfaces[i].material)
               {
                  this.surfaces[i].material.dispose();
               }
               this.surfaces[i].dispose();
            }
         }
         this.surfaces = null;
         super.dispose();
      }
      
      override public function upload(scene:Scene3D, includeChildren:Boolean = true) : void
      {
         var s:Surface3D = null;
         super.upload(scene,includeChildren);
         for each(s in this.surfaces)
         {
            s.upload(scene);
         }
      }
      
      override public function download(includeChildren:Boolean = true) : void
      {
         var s:Surface3D = null;
         super.download();
         for each(s in this.surfaces)
         {
            s.download();
         }
      }
      
      override public function clone() : Pivot3D
      {
         var surf:Surface3D = null;
         var c:Pivot3D = null;
         var n:Mesh3D = new Mesh3D(name);
         n.copyFrom(this);
         n.useHandCursor = this.useHandCursor;
         n.bounds = this._bounds;
         for each(surf in this.surfaces)
         {
            n.surfaces.push(surf.clone());
         }
         if(this.modifier)
         {
            n.modifier = this.modifier.clone();
         }
         for each(c in children)
         {
            if(!c.lock)
            {
               n.addChild(c.clone());
            }
         }
         return n;
      }
      
      override public function getChildByName(name:String, startIndex:int = 0, includeChildren:Boolean = true) : Pivot3D
      {
         var child:Pivot3D = super.getChildByName(name,startIndex,includeChildren);
         if(!child && includeChildren && this.modifier is SkinModifier)
         {
            child = SkinModifier(this.modifier).root.getChildByName(name,startIndex,includeChildren);
         }
         return child;
      }
      
      override public function setMaterial(material:Material3D, includeChildren:Boolean = true) : void
      {
         var surf:Surface3D = null;
         super.setMaterial(material,includeChildren);
         for each(surf in this.surfaces)
         {
            surf.material = material;
         }
      }
      
      public function updateBoundings() : void
      {
         this._bounds = null;
         this._bounds = this.bounds;
      }
      
      public function get bounds() : Boundings3D
      {
         var s:Surface3D = null;
         if(this._bounds)
         {
            return this._bounds;
         }
         this._bounds = new Boundings3D();
         this._bounds.min.setTo(10000000,10000000,10000000);
         this._bounds.max.setTo(-10000000,-10000000,-10000000);
         for each(s in this.surfaces)
         {
            if(!s.bounds)
            {
               s.updateBoundings();
            }
            Vector3DUtils.min(s.bounds.min,this._bounds.min,this._bounds.min);
            Vector3DUtils.max(s.bounds.max,this._bounds.max,this._bounds.max);
         }
         this._bounds.length.x = this._bounds.max.x - this._bounds.min.x;
         this._bounds.length.y = this._bounds.max.y - this._bounds.min.y;
         this._bounds.length.z = this._bounds.max.z - this._bounds.min.z;
         this._bounds.center.x = this._bounds.length.x * 0.5 + this._bounds.min.x;
         this._bounds.center.y = this._bounds.length.y * 0.5 + this._bounds.min.y;
         this._bounds.center.z = this._bounds.length.z * 0.5 + this._bounds.min.z;
         this._bounds.radius = Vector3D.distance(this._bounds.center,this._bounds.max);
         return this._bounds;
      }
      
      public function set bounds(value:Boundings3D) : void
      {
         this._bounds = value;
      }
      
      override public function getTextures(includeChildren:Boolean = true, out:Vector.<Texture3D> = null) : Vector.<Texture3D>
      {
         var m:FLSLMaterial = null;
         var p:FLSLProgram = null;
         var s:FLSLSampler = null;
         out = super.getTextures(includeChildren,out);
         var length:int = int(this.surfaces.length);
         for(var i:int = 0; i < length; i++)
         {
            if(this.surfaces[i].material is FLSLMaterial)
            {
               m = this.surfaces[i].material as FLSLMaterial;
               if(Boolean(m) && Boolean(!m.programs) && Boolean(scene))
               {
                  m.upload(scene);
               }
               for each(p in m.programs)
               {
                  for each(s in p.samplers)
                  {
                     if(Boolean(s.value) && out.indexOf(s.value) == -1)
                     {
                        out.push(s.value);
                     }
                  }
               }
            }
         }
         return out;
      }
      
      override public function getMaterials(includeChildren:Boolean = true, out:Vector.<Material3D> = null) : Vector.<Material3D>
      {
         out = super.getMaterials(includeChildren,out);
         var length:int = int(this.surfaces.length);
         for(var i:int = 0; i < length; i++)
         {
            if(out.indexOf(this.surfaces[i].material) == -1)
            {
               out.push(this.surfaces[i].material);
            }
         }
         return out;
      }
      
      override public function getMaterialByName(name:String, includeChildren:Boolean = true) : Material3D
      {
         var surf:Surface3D = null;
         var c:Pivot3D = null;
         var material:Material3D = null;
         for each(surf in this.surfaces)
         {
            if(surf.material.name == name)
            {
               return surf.material;
            }
         }
         if(includeChildren)
         {
            for each(c in children)
            {
               material = c.getMaterialByName(name);
               if(material)
               {
                  return material;
               }
            }
         }
         return null;
      }
      
      override public function replaceMaterial(source:Material3D, replaceFor:Material3D, includeChildren:Boolean = true) : void
      {
         var surf:Surface3D = null;
         super.replaceMaterial(source,replaceFor,includeChildren);
         for each(surf in this.surfaces)
         {
            if(surf.material == source)
            {
               surf.material = replaceFor;
            }
         }
      }
      
      override public function updateTransforms(includeChildren:Boolean = false) : void
      {
         super.updateTransforms(includeChildren);
         this._updateBoundsScale = true;
      }
      
      override public function get inView() : Boolean
      {
         this._inView = false;
         if(!visible)
         {
            return false;
         }
         if(this._bounds)
         {
            if(this._updateBoundsScale)
            {
               Matrix3DUtils.transformVector(world,this._bounds.center,this._boundsCenter);
               Matrix3DUtils.getScale(world,_bScale);
               this._boundsRadius = this._bounds.radius * Math.max(_bScale.x,_bScale.y,_bScale.z);
               this._updateBoundsScale = false;
            }
            Device3D.view.copyRawDataTo(_bRaw);
            _bCenter.x = this._boundsCenter.x * _bRaw[0] + this._boundsCenter.y * _bRaw[4] + this._boundsCenter.z * _bRaw[8] + _bRaw[12];
            _bCenter.y = this._boundsCenter.x * _bRaw[1] + this._boundsCenter.y * _bRaw[5] + this._boundsCenter.z * _bRaw[9] + _bRaw[13];
            _bCenter.z = this._boundsCenter.x * _bRaw[2] + this._boundsCenter.y * _bRaw[6] + this._boundsCenter.z * _bRaw[10] + _bRaw[14];
            if(_sortMode & SORT_CENTER)
            {
               priority = _bCenter.z / Device3D.camera.far * 100000;
            }
            else if(_sortMode & SORT_NEAR)
            {
               priority = (_bCenter.z - this._boundsRadius) / Device3D.camera.far * 100000;
            }
            else if(_sortMode & SORT_FAR)
            {
               priority = (_bCenter.z + this._boundsRadius) / Device3D.camera.far * 100000;
            }
            if(_bCenter.x * _bCenter.x + _bCenter.y * _bCenter.y + _bCenter.z * _bCenter.z <= this._boundsRadius * this._boundsRadius)
            {
               return true;
            }
            if(!Device3D.camera.isSphereInView(_bCenter,this._boundsRadius))
            {
               return false;
            }
         }
         else
         {
            getPosition(false,this._boundsCenter);
            Matrix3DUtils.transformVector(Device3D.view,this._boundsCenter,_bCenter);
            priority = _bCenter.z / Device3D.camera.far * 100000;
         }
         return true;
      }
      
      public function getScreenRect(out:Rectangle = null, camera:Camera3D = null, viewPort:Rectangle = null) : Rectangle
      {
         if(!this._bounds)
         {
            return null;
         }
         if(!out)
         {
            out = new Rectangle();
         }
         if(!viewPort)
         {
            viewPort = Device3D.scene.viewPort;
         }
         if(!camera)
         {
            camera = Device3D.camera;
         }
         Device3D.temporal0.copyFrom(world);
         Device3D.temporal0.append(camera.viewProjection);
         var inFront:Boolean = false;
         var t:Vector3D = this.projectCorner(0,Device3D.temporal0);
         if(t.w > 0)
         {
            inFront = true;
         }
         out.setTo(t.x,t.y,t.x,t.y);
         for(var i:int = 1; i < 8; i++)
         {
            t = this.projectCorner(i,Device3D.temporal0);
            if(t.w > 0)
            {
               inFront = true;
            }
            if(t.x < out.x)
            {
               out.x = t.x;
            }
            if(t.y > out.y)
            {
               out.y = t.y;
            }
            if(t.x > out.width)
            {
               out.width = t.x;
            }
            if(t.y < out.height)
            {
               out.height = t.y;
            }
         }
         if(!inFront)
         {
            return null;
         }
         out.y = -out.y;
         out.width -= out.x;
         out.height = -out.height - out.y;
         var w2:Number = viewPort.width * 0.5;
         var h2:Number = viewPort.height * 0.5;
         out.x = out.x * w2 + w2 + viewPort.x;
         out.y = out.y * h2 + h2 + viewPort.y;
         out.width *= w2;
         out.height *= h2;
         if(out.x < 0)
         {
            out.width += out.x;
            out.x = 0;
         }
         if(out.y < 0)
         {
            out.height += out.y;
            out.y = 0;
         }
         if(out.right > viewPort.width)
         {
            out.right = viewPort.width;
         }
         if(out.bottom > viewPort.height)
         {
            out.bottom = viewPort.height;
         }
         return out;
      }
      
      private function projectCorner(i:int, m:Matrix3D) : Vector3D
      {
         switch(i)
         {
            case 0:
               _bCenter.setTo(this._bounds.min.x,this._bounds.min.y,this._bounds.min.z);
               break;
            case 1:
               _bCenter.setTo(this._bounds.max.x,this._bounds.min.y,this._bounds.min.z);
               break;
            case 2:
               _bCenter.setTo(this._bounds.min.x,this._bounds.max.y,this._bounds.min.z);
               break;
            case 3:
               _bCenter.setTo(this._bounds.max.x,this._bounds.max.y,this._bounds.min.z);
               break;
            case 4:
               _bCenter.setTo(this._bounds.min.x,this._bounds.min.y,this._bounds.max.z);
               break;
            case 5:
               _bCenter.setTo(this._bounds.max.x,this._bounds.min.y,this._bounds.max.z);
               break;
            case 6:
               _bCenter.setTo(this._bounds.min.x,this._bounds.max.y,this._bounds.max.z);
               break;
            case 7:
               _bCenter.setTo(this._bounds.max.x,this._bounds.max.y,this._bounds.max.z);
         }
         return Utils3D.projectVector(m,_bCenter);
      }
      
      override public function addEventListener(type:String, listener:Function, useCapture:Boolean = false, priority:int = 0, useWeakReference:Boolean = false) : void
      {
         var mouseEvents:Boolean = _eventFlags >= CLICK ? true : false;
         switch(type)
         {
            case MouseEvent3D.CLICK:
               _eventFlags |= CLICK;
               break;
            case MouseEvent3D.MOUSE_DOWN:
               _eventFlags |= MOUSE_DOWN;
               break;
            case MouseEvent3D.MOUSE_MOVE:
               _eventFlags |= MOUSE_MOVE;
               break;
            case MouseEvent3D.MOUSE_OUT:
               _eventFlags |= MOUSE_OUT;
               break;
            case MouseEvent3D.MOUSE_OVER:
               _eventFlags |= MOUSE_OVER;
               break;
            case MouseEvent3D.MOUSE_UP:
               _eventFlags |= MOUSE_UP;
               break;
            case MouseEvent3D.MOUSE_WHEEL:
               _eventFlags |= MOUSE_WHELL;
         }
         if(Boolean(scene) && Boolean(!mouseEvents) && _eventFlags >= CLICK)
         {
            scene.insertIntoScene(this,false,false,true);
         }
         super.addEventListener(type,listener,useCapture,priority,useWeakReference);
      }
      
      override public function removeEventListener(type:String, listener:Function, useCapture:Boolean = false) : void
      {
         super.removeEventListener(type,listener,useCapture);
         switch(type)
         {
            case MouseEvent3D.CLICK:
               if(!hasEventListener(type))
               {
                  _eventFlags |= CLICK;
                  _eventFlags -= CLICK;
               }
               break;
            case MouseEvent3D.MOUSE_DOWN:
               if(!hasEventListener(type))
               {
                  _eventFlags |= MOUSE_DOWN;
                  _eventFlags -= MOUSE_DOWN;
               }
               break;
            case MouseEvent3D.MOUSE_MOVE:
               if(!hasEventListener(type))
               {
                  _eventFlags |= MOUSE_MOVE;
                  _eventFlags -= MOUSE_MOVE;
               }
               break;
            case MouseEvent3D.MOUSE_OUT:
               if(!hasEventListener(type))
               {
                  _eventFlags |= MOUSE_OUT;
                  _eventFlags -= MOUSE_OUT;
               }
               break;
            case MouseEvent3D.MOUSE_OVER:
               if(!hasEventListener(type))
               {
                  _eventFlags |= MOUSE_OVER;
                  _eventFlags -= MOUSE_OVER;
               }
               break;
            case MouseEvent3D.MOUSE_UP:
               if(!hasEventListener(type))
               {
                  _eventFlags |= MOUSE_UP;
                  _eventFlags -= MOUSE_UP;
               }
               break;
            case MouseEvent3D.MOUSE_WHEEL:
               if(!hasEventListener(type))
               {
                  _eventFlags |= MOUSE_WHELL;
                  _eventFlags -= MOUSE_WHELL;
               }
         }
         if(Boolean(scene) && _eventFlags < CLICK)
         {
            scene.removeFromScene(this,false,false,true);
         }
      }
      
      override public function draw(includeChildren:Boolean = true, material:Material3D = null) : void
      {
         var length:int = 0;
         var i:int = 0;
         if(!_scene)
         {
            this.upload(Device3D.scene);
         }
         if(_eventFlags & ENTER_DRAW_FLAG)
         {
            dispatchEvent(_enterDrawEvent);
         }
         if(this.inView)
         {
            this.modifier.draw(this,material);
         }
         if(includeChildren)
         {
            length = int(children.length);
            i = 0;
            while(i < length)
            {
               children[i].draw(includeChildren,material);
               i++;
            }
         }
         if(_eventFlags & EXIT_DRAW_FLAG)
         {
            dispatchEvent(_exitDrawEvent);
         }
      }
   }
}

