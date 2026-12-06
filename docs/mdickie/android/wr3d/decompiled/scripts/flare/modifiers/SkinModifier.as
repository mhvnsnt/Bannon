package flare.modifiers
{
   import flare.basic.*;
   import flare.core.*;
   import flare.materials.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.display3D.*;
   import flash.events.*;
   import flash.geom.*;
   import flash.utils.*;
   
   public class SkinModifier extends Modifier implements IEventDispatcher
   {
      
      private static var _changeEvent:Event = new Event(Event.CHANGE);
      
      public var mesh:Mesh3D;
      
      public var bindTransform:Matrix3D = new Matrix3D();
      
      public var bones:Vector.<Pivot3D>;
      
      public var skinData:Vector.<Vector.<int>>;
      
      public var invBoneMatrix:Vector.<Matrix3D> = new Vector.<Matrix3D>();
      
      public var root:Pivot3D = new Pivot3D("Root");
      
      private var _totalFrames:int;
      
      private var _transformList:Vector.<Pivot3D>;
      
      private var _events:EventDispatcher;
      
      private var _blending:Dictionary = new Dictionary(true);
      
      public function SkinModifier()
      {
         super();
         this._events = new EventDispatcher(this);
      }
      
      public static function split(skin:SkinModifier, surfaces:Vector.<Surface3D>) : void
      {
         var surf:Surface3D = null;
         var data:Surface3D = null;
         var bonesPerVertex:int = 0;
         var addeddBones:Dictionary = null;
         var sortedBones:Array = null;
         var last:int = 0;
         var idx:* = 0;
         var length:int = 0;
         var offsetS:int = 0;
         var offsetL:int = 0;
         var temp:Vector.<Number> = null;
         var a:uint = 0;
         var b:uint = 0;
         var c:uint = 0;
         var bone:int = 0;
         var x:int = 0;
         var y:int = 0;
         var z:int = 0;
         var newSurf:Surface3D = null;
         skin.skinData = new Vector.<Vector.<int>>();
         var maxBones:int = Device3D.maxBonesPerSurface;
         var newSurfaces:Vector.<Surface3D> = new Vector.<Surface3D>();
         for(var surfIndex:int = 0; surfIndex < surfaces.length; surfIndex++)
         {
            surf = surfaces[surfIndex];
            data = surf.sources[Surface3D.SKIN_INDICES] || surf;
            bonesPerVertex = int(data.format[Surface3D.SKIN_INDICES].substr(-1));
            addeddBones = new Dictionary();
            sortedBones = [];
            if(surf.numTriangles == -1)
            {
               surf.numTriangles = surf.indexVector.length / 3;
            }
            last = 0;
            idx = surf.firstIndex;
            length = idx + surf.numTriangles * 3;
            offsetS = data.offset[Surface3D.SKIN_INDICES];
            offsetL = offsetS + bonesPerVertex;
            temp = data.vertexVector.concat();
            while(idx < length)
            {
               a = surf.indexVector[idx++];
               b = surf.indexVector[idx++];
               c = surf.indexVector[idx++];
               for(bone = offsetS; bone < offsetL; bone++)
               {
                  x = temp[a * data.sizePerVertex + bone];
                  y = temp[b * data.sizePerVertex + bone];
                  z = temp[c * data.sizePerVertex + bone];
                  if(addeddBones[x] == undefined)
                  {
                     addeddBones[x] = sortedBones.length;
                     sortedBones.push(x / 3);
                  }
                  if(addeddBones[y] == undefined)
                  {
                     addeddBones[y] = sortedBones.length;
                     sortedBones.push(y / 3);
                  }
                  if(addeddBones[z] == undefined)
                  {
                     addeddBones[z] = sortedBones.length;
                     sortedBones.push(z / 3);
                  }
                  data.vertexVector[a * data.sizePerVertex + bone] = addeddBones[x] * 3;
                  data.vertexVector[b * data.sizePerVertex + bone] = addeddBones[y] * 3;
                  data.vertexVector[c * data.sizePerVertex + bone] = addeddBones[z] * 3;
               }
               if(sortedBones.length > maxBones || idx == length)
               {
                  if(sortedBones.length > maxBones)
                  {
                     idx -= 3;
                     sortedBones.length = maxBones;
                  }
                  if(sortedBones.length > 0)
                  {
                     newSurf = surf.clone();
                     newSurf.name = "instanceOf " + surf.name;
                     newSurf.firstIndex = last;
                     newSurf.numTriangles = (idx - last) / 3;
                     newSurfaces.push(newSurf);
                     skin.skinData.push(Vector.<int>(sortedBones));
                  }
                  addeddBones = new Dictionary();
                  sortedBones = [];
                  last = idx;
               }
            }
         }
         surfaces.length = 0;
         for each(surf in newSurfaces)
         {
            surfaces.push(surf);
         }
      }
      
      public static function updatePolys(skin:SkinModifier, mesh:Mesh3D) : void
      {
         var i:int = 0;
         var bonePivot:Pivot3D = null;
         var index:* = 0;
         var s:Surface3D = null;
         var data:Vector.<int> = null;
         var boneCount:int = 0;
         var transforms:Vector.<Matrix3D> = null;
         var b:int = 0;
         var pIndex:* = 0;
         var src:Surface3D = null;
         var indices:int = 0;
         var weights:int = 0;
         var bonesPerVertex:int = 0;
         var size:int = 0;
         var end:int = 0;
         var vertex:Vector.<Number> = null;
         var srcVector:Vector.<Number> = null;
         var srcSize:int = 0;
         var siv:Vector.<uint> = null;
         var bone:int = 0;
         var i0:int = 0;
         var i1:int = 0;
         var i2:int = 0;
         var boneIndex:int = 0;
         var boneWeight:Number = NaN;
         var p:Poly3D = null;
         var length:int = int(skin._transformList.length);
         var frame:int = mesh.currentFrame % skin.totalFrames;
         for(i = 0; i < length; i++)
         {
            bonePivot = skin._transformList[i];
            if(bonePivot.frames)
            {
               bonePivot.transform.copyFrom(bonePivot.frames[frame]);
            }
            bonePivot.dirty = true;
         }
         var bounds:Boundings3D = new Boundings3D();
         bounds.min.setTo(10000000,10000000,10000000);
         bounds.max.setTo(-10000000,-10000000,-10000000);
         var v0:Vector3D = new Vector3D();
         var v1:Vector3D = new Vector3D();
         var v2:Vector3D = new Vector3D();
         var t:Vector3D = new Vector3D();
         for each(s in mesh.surfaces)
         {
            if(!s.polys)
            {
               Surface3DUtils.buildPolys(s);
            }
            data = skin.skinData[index++];
            boneCount = int(data.length);
            transforms = new Vector.<Matrix3D>();
            for(b = 0; b < boneCount; b++)
            {
               bone = data[b];
               Device3D.temporal0.copyFrom(skin.invBoneMatrix[bone]);
               Device3D.temporal0.append(skin.bones[bone].world);
               transforms[b] = Device3D.temporal0.clone();
            }
            pIndex = int(s.firstIndex / 3);
            src = s.sources[Surface3D.SKIN_INDICES] || s;
            indices = src.offset[Surface3D.SKIN_INDICES];
            weights = src.offset[Surface3D.SKIN_WEIGHTS];
            bonesPerVertex = int(src.format[Surface3D.SKIN_INDICES].substr(-1));
            size = s.sizePerVertex;
            end = s.firstIndex + s.numTriangles * 3;
            vertex = s.vertexVector;
            srcVector = src.vertexVector;
            srcSize = src.sizePerVertex;
            siv = s.indexVector;
            for(i = s.firstIndex; i < end; i += 3)
            {
               i0 = int(siv[i + 2]);
               i1 = int(siv[i + 1]);
               i2 = int(siv[i]);
               v0.setTo(0,0,0);
               v1.setTo(0,0,0);
               v2.setTo(0,0,0);
               for(bone = 0; bone < bonesPerVertex; bone++)
               {
                  boneIndex = srcVector[i0 * srcSize + indices + bone] / 3;
                  boneWeight = srcVector[i0 * srcSize + weights + bone];
                  t.x = vertex[i0 * size];
                  t.y = vertex[i0 * size + 1];
                  t.z = vertex[i0 * size + 2];
                  Matrix3DUtils.transformVector(transforms[boneIndex],t,t);
                  t.scaleBy(boneWeight);
                  v0.incrementBy(t);
                  boneIndex = srcVector[i1 * srcSize + indices + bone] / 3;
                  boneWeight = srcVector[i1 * srcSize + weights + bone];
                  t.x = vertex[i1 * size];
                  t.y = vertex[i1 * size + 1];
                  t.z = vertex[i1 * size + 2];
                  Matrix3DUtils.transformVector(transforms[boneIndex],t,t);
                  t.scaleBy(boneWeight);
                  v1.incrementBy(t);
                  boneIndex = srcVector[i2 * srcSize + indices + bone] / 3;
                  boneWeight = srcVector[i2 * srcSize + weights + bone];
                  t.x = vertex[i2 * size];
                  t.y = vertex[i2 * size + 1];
                  t.z = vertex[i2 * size + 2];
                  Matrix3DUtils.transformVector(transforms[boneIndex],t,t);
                  t.scaleBy(boneWeight);
                  v2.incrementBy(t);
               }
               Vector3DUtils.min(bounds.min,v0,bounds.min);
               Vector3DUtils.min(bounds.min,v1,bounds.min);
               Vector3DUtils.min(bounds.min,v2,bounds.min);
               Vector3DUtils.max(bounds.max,v0,bounds.max);
               Vector3DUtils.max(bounds.max,v1,bounds.max);
               Vector3DUtils.max(bounds.max,v2,bounds.max);
               if(s.polys)
               {
                  p = s.polys[pIndex++];
                  p.v0.x = v0.x;
                  p.v0.y = v0.y;
                  p.v0.z = v0.z;
                  p.v1.x = v1.x;
                  p.v1.y = v1.y;
                  p.v1.z = v1.z;
                  p.v2.x = v2.x;
                  p.v2.y = v2.y;
                  p.v2.z = v2.z;
                  p.update();
               }
            }
         }
         bounds.length.x = bounds.max.x - bounds.min.x;
         bounds.length.y = bounds.max.y - bounds.min.y;
         bounds.length.z = bounds.max.z - bounds.min.z;
         bounds.center.x = bounds.min.x + bounds.length.x * 0.5;
         bounds.center.y = bounds.min.y + bounds.length.y * 0.5;
         bounds.center.z = bounds.min.z + bounds.length.z * 0.5;
         bounds.radius = Vector3D.distance(bounds.center,bounds.max);
         mesh.bounds = bounds;
      }
      
      override public function clone() : Modifier
      {
         return this;
      }
      
      public function addBone(pivot:Pivot3D) : int
      {
         if(!this.bones)
         {
            this.bones = new Vector.<Pivot3D>();
         }
         if(Boolean(pivot.frames) && pivot.frames.length > this._totalFrames)
         {
            this._totalFrames = pivot.frames.length;
         }
         return this.bones.push(pivot) - 1;
      }
      
      public function update() : void
      {
         var p:Pivot3D = null;
         if(!this._transformList)
         {
            this._totalFrames = 0;
            this._transformList = new Vector.<Pivot3D>();
            this.root.lock = true;
            for each(p in this.root.children)
            {
               this.addBoneToList(p);
            }
            for each(p in this._transformList)
            {
               while(Boolean(p.frames) && p.frames.length < this._totalFrames)
               {
                  p.frames.push(p.frames[p.frames.length - 1]);
               }
            }
         }
      }
      
      public function setBlendingState(mesh:Mesh3D) : void
      {
         var p:Pivot3D = null;
         var m:Matrix3D = null;
         this.setFrame(mesh);
         var length:int = int(this._transformList.length);
         var blend:Dictionary = this._blending[mesh] || new Dictionary(true);
         this._blending[mesh] = blend;
         for(var i:int = 0; i < length; i++)
         {
            p = this._transformList[i];
            m = blend[p] || new Matrix3D();
            m.copyFrom(p.transform);
            blend[p] = m;
         }
      }
      
      private function setFrame(mesh:Mesh3D) : void
      {
         var i:int = 0;
         var p:Pivot3D = null;
         var label:Label3D = null;
         var from:int = 0;
         var to:int = 0;
         var labelLength:int = 0;
         var toFrame:int = 0;
         var percent:Number = NaN;
         var length:int = int(this._transformList.length);
         var currFrame:int = mesh.currentFrame;
         var smooth:int = mesh.animationSmoothMode;
         if(mesh.frameSpeed >= 1 && currFrame == mesh.currentFrame || smooth == Pivot3D.ANIMATION_SMOOTH_NONE)
         {
            for(i = 0; i < length; i++)
            {
               p = this._transformList[i];
               if(p.frames)
               {
                  p.transform.copyFrom(p.frames[currFrame]);
               }
               p.dirty = true;
            }
         }
         else
         {
            label = mesh.currentLabel;
            if(!label)
            {
               from = 0;
               to = this._totalFrames;
            }
            else
            {
               from = label.from;
               to = label.to;
            }
            labelLength = to - from;
            toFrame = currFrame + 1 - from;
            percent = mesh.currentFrame - currFrame;
            if(mesh.animationMode == Pivot3D.ANIMATION_LOOP_MODE)
            {
               toFrame %= labelLength;
            }
            else if(mesh.animationMode == Pivot3D.ANIMATION_STOP_MODE)
            {
               if(toFrame > labelLength)
               {
                  toFrame = labelLength;
               }
            }
            for(i = 0; i < length; i++)
            {
               p = this._transformList[i];
               if(p.frames)
               {
                  p.transform.copyFrom(p.frames[currFrame]);
                  if(smooth == Pivot3D.ANIMATION_SMOOTH_NORMAL)
                  {
                     p.transform.interpolateTo(p.frames[toFrame + from],percent);
                  }
                  else
                  {
                     Matrix3DUtils.interpolateTo(p.transform,p.frames[toFrame + from],percent);
                  }
               }
               p.dirty = true;
            }
         }
      }
      
      override public function draw(mesh:Mesh3D, material:Material3D = null) : void
      {
         var i:int = 0;
         var p:Pivot3D = null;
         var index:* = 0;
         var surf:Surface3D = null;
         var blend:Dictionary = null;
         var data:Vector.<int> = null;
         var boneCount:int = 0;
         var b:int = 0;
         var bone:int = 0;
         var length:int = int(this._transformList.length);
         var currFrame:int = mesh.currentFrame;
         var transform:Boolean = true;
         var smooth:int = mesh.animationSmoothMode;
         this.setFrame(mesh);
         if(mesh.blendValue != 1)
         {
            blend = this._blending[mesh];
            for(i = 0; i < length; i++)
            {
               p = this._transformList[i];
               if(p.frames)
               {
                  if(smooth == Pivot3D.ANIMATION_SMOOTH_NORMAL)
                  {
                     p.transform.interpolateTo(Matrix3D(blend[p]),1 - mesh.blendValue);
                  }
                  else
                  {
                     Matrix3DUtils.interpolateTo(p.transform,Matrix3D(blend[p]),1 - mesh.blendValue);
                  }
               }
               p.dirty = true;
            }
         }
         if(this._events.hasEventListener(Event.CHANGE))
         {
            this.dispatchEvent(_changeEvent);
         }
         Device3D.global.copyFrom(mesh.world);
         Device3D.worldViewProj.copyFrom(Device3D.global);
         Device3D.worldViewProj.append(Device3D.viewProj);
         ++Device3D.objectsDrawn;
         for each(surf in mesh.surfaces)
         {
            data = this.skinData[index++];
            if(surf.visible)
            {
               boneCount = int(data.length);
               for(b = 0; b < boneCount; b++)
               {
                  bone = data[b];
                  Device3D.temporal0.copyFrom(this.invBoneMatrix[bone]);
                  Device3D.temporal0.append(this.bones[bone].world);
                  Device3D.temporal0.copyRawDataTo(Device3D.bones,b * 12,true);
               }
               Material3D(material || surf.material).draw(mesh,surf,surf.firstIndex,surf.numTriangles);
            }
         }
      }
      
      private function addBoneToList(pivot:Pivot3D) : void
      {
         var p:Pivot3D = null;
         pivot.lock = true;
         for each(p in pivot.children)
         {
            this.addBoneToList(p);
         }
         if(Boolean(pivot.frames) && pivot.frames.length > this._totalFrames)
         {
            this._totalFrames = pivot.frames.length;
         }
         this._transformList.push(pivot);
      }
      
      public function get totalFrames() : int
      {
         return this._totalFrames;
      }
      
      public function set totalFrames(value:int) : void
      {
         this._totalFrames = value;
      }
      
      public function addEventListener(type:String, listener:Function, useCapture:Boolean = false, priority:int = 0, useWeakReference:Boolean = false) : void
      {
         this._events.addEventListener(type,listener,useCapture,priority,useWeakReference);
      }
      
      public function removeEventListener(type:String, listener:Function, useCapture:Boolean = false) : void
      {
         this._events.removeEventListener(type,listener,useCapture);
      }
      
      public function dispatchEvent(event:Event) : Boolean
      {
         return this._events.dispatchEvent(event);
      }
      
      public function hasEventListener(type:String) : Boolean
      {
         return this._events.hasEventListener(type);
      }
      
      public function willTrigger(type:String) : Boolean
      {
         return this._events.willTrigger(type);
      }
   }
}

