package flare.core
{
   import flare.basic.*;
   import flare.flsl.*;
   import flare.materials.*;
   import flare.materials.filters.*;
   import flare.modifiers.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.display3D.*;
   import flash.geom.*;
   
   public class ShadowProjector3D extends Light3D
   {
      
      private static var DepthPass:Class = ShadowProjector3D_DepthPass;
      
      private static var ShadowPass:Class = ShadowProjector3D_ShadowPass;
      
      public static const QUALITY_TINY:int = 128;
      
      public static const QUALITY_LOW:int = 256;
      
      public static const QUALITY_MEDIUM:int = 512;
      
      public static const QUALITY_HIGH:int = 1024;
      
      public static const QUALITY_BEST:int = 2048;
      
      private var _camera:Camera3D;
      
      private var _debug:Boolean = false;
      
      private var _depthTexture:Texture3D;
      
      private var _cascades:int;
      
      private var _quality:int;
      
      private var _autoFade:Boolean = false;
      
      private var _mapSize:int;
      
      private var _bias:Number = 0.0002;
      
      private var _scissorRec:Rectangle;
      
      private var _build:Boolean = false;
      
      private var _depth:FLSLMaterial;
      
      private var _depthSkin:FLSLMaterial;
      
      private var _depthKill:FLSLMaterial;
      
      private var _shadow:FLSLMaterial;
      
      private var _shadowSkin:FLSLMaterial;
      
      private var _shadowKill:FLSLMaterial;
      
      private var _corners:Vector.<Vector3D>;
      
      private var _wCorners:Vector.<Vector3D>;
      
      private var _projection:Vector.<Matrix3D>;
      
      private var _lightViewProjection:Vector.<Matrix3D>;
      
      private var _min:Vector3D = new Vector3D();
      
      private var _max:Vector3D = new Vector3D();
      
      private var _size:Vector3D = new Vector3D();
      
      private var _splits:Vector.<Number>;
      
      public var casters:Vector.<Pivot3D>;
      
      public var receivers:Vector.<Pivot3D>;
      
      public var depth:Number = 5000;
      
      public var filter:Number = 500;
      
      public var autoFadeStrength:Number = 1;
      
      private var _near:Number = 0.1;
      
      private var _far:Number = 300;
      
      private var _splitStrength:Number = 0.5;
      
      private var _fov:Number;
      
      private var _dir:Vector3D = new Vector3D();
      
      public function ShadowProjector3D(name:String = "Shadow Projector", quality:int = 2048, cascades:int = 1)
      {
         super(name,Light3D.DIRECTIONAL);
         this._cascades = cascades;
         this._quality = quality;
         layer = -1000;
      }
      
      override public function upload(scene:Scene3D, includeChildren:Boolean = true) : void
      {
         super.upload(scene,includeChildren);
         if(!this._build)
         {
            this.build();
         }
      }
      
      override internal function addedToScene(scene:Scene3D) : void
      {
         if(!scene.lights.projectors)
         {
            scene.lights.projectors = new Vector.<ShadowProjector3D>();
         }
         scene.lights.projectors.push(this);
         super.addedToScene(scene);
         if(!this._build)
         {
            this.build();
         }
      }
      
      override internal function removedFromScene() : void
      {
         this._build = false;
         scene.lights.projectors.splice(scene.lights.projectors.indexOf(this),1);
         if(scene.lights.projectors.length == 0)
         {
            scene.lights.projectors = null;
         }
         super.removedFromScene();
      }
      
      override public function clone() : Pivot3D
      {
         var c:Pivot3D = null;
         var n:ShadowProjector3D = new ShadowProjector3D(name,this.quality,this.cascades);
         n.copyFrom(this);
         n.debug = this.debug;
         n.near = this.near;
         n.far = this.far;
         n.splitStrength = this.splitStrength;
         n.autoFade = this.autoFade;
         n.autoFadeStrength = this.autoFadeStrength;
         n.filter = this.filter;
         n.depth = this.depth;
         n.setParams(color.x * 255 << 16 ^ color.y * 255 << 8 ^ color.z * 255,radius,attenuation,multiplier,infinite);
         for each(c in children)
         {
            if(!c.lock)
            {
               n.addChild(c.clone());
            }
         }
         return n;
      }
      
      override public function dispose() : void
      {
         super.dispose();
         this._camera = null;
         this._depthTexture.dispose();
         this._depthTexture = null;
         this._scissorRec = null;
         this._depth.dispose();
         this._depth = null;
         this._depthSkin.dispose();
         this._depthSkin = null;
         this._depthKill.dispose();
         this._depthKill = null;
         this._shadow.dispose();
         this._shadow = null;
         this._shadowSkin.dispose();
         this._shadowSkin = null;
         this._shadowKill.dispose();
         this._shadowKill = null;
         this._corners = null;
         this._wCorners = null;
         this._projection = null;
         this._lightViewProjection = null;
         this._min = null;
         this._max = null;
         this._size = null;
         this._splits = null;
         this._dir = null;
         this.casters = null;
         this.receivers = null;
      }
      
      public function get depthTexture() : Texture3D
      {
         return this._depthTexture;
      }
      
      public function get debug() : Boolean
      {
         return this._debug;
      }
      
      public function set debug(value:Boolean) : void
      {
         this._debug = value;
         this._build = false;
      }
      
      public function get autoFade() : Boolean
      {
         return this._autoFade;
      }
      
      public function set autoFade(value:Boolean) : void
      {
         this._autoFade = value;
         this._build = false;
      }
      
      public function get far() : Number
      {
         return this._far;
      }
      
      public function set far(value:Number) : void
      {
         this._far = value;
         this.computeSplites();
      }
      
      public function get near() : Number
      {
         return this._near;
      }
      
      public function set near(value:Number) : void
      {
         this._near = value;
         this.computeSplites();
      }
      
      public function get splitStrength() : Number
      {
         return this._splitStrength;
      }
      
      public function set splitStrength(value:Number) : void
      {
         this._splitStrength = value;
         this.computeSplites();
      }
      
      public function get quality() : int
      {
         return this._quality;
      }
      
      public function set quality(value:int) : void
      {
         this._quality = value;
         this._build = false;
      }
      
      public function get cascades() : int
      {
         return this._cascades;
      }
      
      public function set cascades(value:int) : void
      {
         this._cascades = value;
         this._build = false;
      }
      
      public function get bias() : Number
      {
         return this._bias * 10000;
      }
      
      public function set bias(value:Number) : void
      {
         this._bias = value / 10000;
      }
      
      private function build() : void
      {
         if(!scene)
         {
            throw new Error("The projector must be uploaded to the scene first.");
         }
         this._build = true;
         this._mapSize = this.cascades > 1 ? int(this.quality * 0.5) : this.quality;
         this._scissorRec = new Rectangle(1,1,this._mapSize - 2,this._mapSize - 2);
         if(this._depthTexture)
         {
            this._depthTexture.dispose();
         }
         if(this.cascades == 1)
         {
            this._depthTexture = new Texture3D(new Rectangle(0,0,this.quality,this.quality),true);
         }
         else if(this.cascades <= 2)
         {
            this._depthTexture = new Texture3D(new Rectangle(0,0,this.quality,this.quality * 0.5),true);
         }
         else
         {
            this._depthTexture = new Texture3D(new Rectangle(0,0,this.quality,this.quality),true);
         }
         this._depthTexture.wrapMode = Texture3D.WRAP_CLAMP;
         this._depthTexture.mipMode = Texture3D.MIP_NONE;
         this._depthTexture.upload(scene);
         this._depth = new FLSLMaterial("depth",new DepthPass(),"shadowDepth_normal");
         this._depthSkin = new FLSLMaterial("depthSkin",null,"shadowDepth_skin");
         this._depthSkin.byteCode = new DepthPass();
         this._depthSkin.params.bones = Vector.<Number>([Device3D.maxBonesPerVertex]);
         this._depthSkin.build();
         this._depthKill = new FLSLMaterial("depthKill",new DepthPass(),"shadowDepth_kill");
         this._shadow = new FLSLMaterial("shadow",null,"shadowMap_normal");
         this._shadow.byteCode = new ShadowPass();
         this._shadow.params.depthMap.value = this._depthTexture;
         this._shadow.params.splits.value = Vector.<Number>([this._cascades]);
         this._shadow.params.autoFade.value = Vector.<Number>([this._autoFade ? 1 : 0]);
         this._shadow.params.debug.value = Vector.<Number>([this._debug ? 1 : 0]);
         this._shadow.params.autoFadeAtten.value = new Vector.<Number>();
         this._shadow.build();
         this._shadowSkin = new FLSLMaterial("shadowSkin",null,"shadowMap_skin");
         this._shadowSkin.byteCode = new ShadowPass();
         this._shadowSkin.params.depthMap.value = this._depthTexture;
         this._shadowSkin.params.splits.value = Vector.<Number>([this._cascades]);
         this._shadowSkin.params.autoFade.value = Vector.<Number>([this._autoFade ? 1 : 0]);
         this._shadowSkin.params.debug.value = Vector.<Number>([this._debug ? 1 : 0]);
         this._shadowSkin.params.autoFadeAtten.value = new Vector.<Number>();
         this._shadowSkin.params.bones = Vector.<Number>([Device3D.maxBonesPerVertex]);
         this._shadowSkin.build();
         this._shadowKill = new FLSLMaterial("shadowSkin",null,"shadowMap_kill");
         this._shadowKill.byteCode = new ShadowPass();
         this._shadowKill.params.depthMap.value = this._depthTexture;
         this._shadowKill.params.splits.value = Vector.<Number>([this._cascades]);
         this._shadowKill.params.autoFade.value = Vector.<Number>([this._autoFade ? 1 : 0]);
         this._shadowKill.params.debug.value = Vector.<Number>([this._debug ? 1 : 0]);
         this._shadowKill.params.autoFadeAtten.value = new Vector.<Number>();
         this._shadowKill.build();
         this.computeSplites();
      }
      
      private function computeSplites() : void
      {
         var partisionFactor:Number = NaN;
         var lerpValue1:Number = NaN;
         var lerpValue2:Number = NaN;
         if(!this._build)
         {
            return;
         }
         var distance_scale:Number = this._far / this._near;
         this._splits = new Vector.<Number>(this._cascades + 1,true);
         for(var i:int = 0; i < this._cascades; i++)
         {
            partisionFactor = 0.5 * i / this._cascades * 2;
            lerpValue1 = this.near + partisionFactor * (this._far - this._near);
            lerpValue2 = this.near * Math.pow(distance_scale,partisionFactor);
            this._splits[i] = (1 - this._splitStrength) * lerpValue1 + this._splitStrength * lerpValue2 + this._near;
         }
         this._splits[i] = this._far;
         var splitNear:Vector.<Number> = new Vector.<Number>(4);
         var splitFar:Vector.<Number> = new Vector.<Number>(4);
         for(i = 0; i < this._cascades; i++)
         {
            splitNear[i] = this._splits[i];
            splitFar[i] = this._splits[i + 1];
         }
         while(i < 4)
         {
            splitNear[i] = this._far;
            splitFar[i] = this._far;
            i++;
         }
         this._shadow.params.lightSplitsNear.value = splitNear;
         this._shadow.params.lightSplitsFar.value = splitFar;
         this._shadowSkin.params.lightSplitsNear.value = splitNear;
         this._shadowSkin.params.lightSplitsFar.value = splitFar;
         this._shadowKill.params.lightSplitsNear.value = splitNear;
         this._shadowKill.params.lightSplitsFar.value = splitFar;
         this.computeCorners();
      }
      
      private function computeCorners() : void
      {
         var split:Number = NaN;
         var sx:Number = NaN;
         var sy:Number = NaN;
         if(!this._build)
         {
            return;
         }
         var cam:Camera3D = this._camera || Device3D.camera;
         var aspectRatio:Number = Number(cam.aspectRatio || 1);
         var count:* = 0;
         this._fov = cam.fieldOfView;
         this._projection = new Vector.<Matrix3D>();
         this._lightViewProjection = new Vector.<Matrix3D>();
         this._corners = new Vector.<Vector3D>();
         this._wCorners = new Vector.<Vector3D>();
         for(var i:int = 0; i <= this._cascades; i++)
         {
            split = this._splits[i];
            sx = cam.zoom * split;
            sy = cam.zoom * split / aspectRatio;
            var _loc8_:Number;
            this._corners[_loc8_ = count++] = new Vector3D(-sx,sy,split);
            var _loc9_:Number;
            this._corners[_loc9_ = count++] = new Vector3D(sx,sy,split);
            var _loc10_:Number;
            this._corners[_loc10_ = count++] = new Vector3D(-sx,-sy,split);
            var _loc11_:Number;
            this._corners[_loc11_ = count++] = new Vector3D(sx,-sy,split);
         }
         for(i = 0; i < this._corners.length; i++)
         {
            this._wCorners[i] = new Vector3D();
         }
         for(i = 0; i < this._cascades; i++)
         {
            this._projection[i] = new Matrix3D();
            this._lightViewProjection[i] = new Matrix3D();
         }
      }
      
      private function updateAllCorners() : void
      {
         var cam:Camera3D = this._camera || Device3D.camera;
         Device3D.temporal0.copyFrom(cam.world);
         Device3D.temporal0.append(invWorld);
         var len:int = int(this._corners.length);
         for(var i:int = 0; i < len; i++)
         {
            Matrix3DUtils.transformVector(Device3D.temporal0,this._corners[i],this._wCorners[i]);
         }
      }
      
      private function updateCascade(index:int = 0) : void
      {
         var from:int = index * 4;
         var len:int = from + 8;
         this._min.copyFrom(this._wCorners[from]);
         this._max.copyFrom(this._wCorners[from]);
         for(var i:int = from; i < len; i++)
         {
            if(this._wCorners[i].x < this._min.x)
            {
               this._min.x = this._wCorners[i].x;
            }
            if(this._wCorners[i].y < this._min.y)
            {
               this._min.y = this._wCorners[i].y;
            }
            if(this._wCorners[i].z < this._min.z)
            {
               this._min.z = this._wCorners[i].z;
            }
            if(this._wCorners[i].x > this._max.x)
            {
               this._max.x = this._wCorners[i].x;
            }
            if(this._wCorners[i].y > this._max.y)
            {
               this._max.y = this._wCorners[i].y;
            }
            if(this._wCorners[i].z > this._max.z)
            {
               this._max.z = this._wCorners[i].z;
            }
         }
         this._size.copyFrom(this._wCorners[from + 2]);
         this._size.decrementBy(this._wCorners[from + 5]);
         var diagonalLength:Number = this._size.length + 2;
         var worldsUnitsPerTexel:Number = diagonalLength / this._mapSize * 2;
         var vBorderOffset:Vector3D = new Vector3D(diagonalLength,diagonalLength,diagonalLength);
         this._size.copyFrom(this._max);
         this._size.decrementBy(this._min);
         vBorderOffset.decrementBy(this._size);
         vBorderOffset.scaleBy(0.5);
         this._max.incrementBy(vBorderOffset);
         this._min.decrementBy(vBorderOffset);
         this._min.scaleBy(1 / worldsUnitsPerTexel);
         this._max.scaleBy(1 / worldsUnitsPerTexel);
         this._min.x = int(this._min.x) * worldsUnitsPerTexel;
         this._min.y = int(this._min.y) * worldsUnitsPerTexel;
         this._min.z = int(this._min.z) * worldsUnitsPerTexel;
         this._max.x = int(this._max.x) * worldsUnitsPerTexel;
         this._max.y = int(this._max.y) * worldsUnitsPerTexel;
         this._max.z = int(this._max.z) * worldsUnitsPerTexel;
         this._min.z = 0;
         this._max.z = this.depth;
         Matrix3DUtils.buildOrthoProjection(this._min.x,this._max.x,this._min.y,this._max.y,this._min.z,this._max.z,this._projection[index]);
      }
      
      private function drawDepth(index:int, x:Number, y:Number) : void
      {
         var m:Mesh3D = null;
         var surfaces:int = 0;
         var s:int = 0;
         var surf:Surface3D = null;
         var shader:Shader3D = null;
         this.updateCascade(index);
         this._scissorRec.x = x + 1;
         this._scissorRec.y = y + 1;
         this._scissorRec.width = this._mapSize - 2;
         this._scissorRec.height = this._mapSize - 2;
         scene.context.setScissorRectangle(this._scissorRec);
         this._lightViewProjection[index].copyFrom(invWorld);
         this._lightViewProjection[index].append(this._projection[index]);
         Device3D.viewProj.copyFrom(this._projection[index]);
         if(this._cascades > 1)
         {
            Device3D.viewProj.appendScale(0.5,0.5,1);
            Device3D.viewProj.appendTranslation(-0.5 + x / this._mapSize,0.5 - y / this._mapSize,0);
         }
         Device3D.viewProj.prepend(invWorld);
         var vec:Vector.<Pivot3D> = this.casters || scene.renderList;
         var len:int = int(vec.length);
         for(var i:int = 0; i < len; i++)
         {
            m = vec[i] as Mesh3D;
            if(!(!m || m.visible == false || !m.castShadows))
            {
               if(Object(m.modifier).constructor == Modifier)
               {
                  Device3D.global.copyFrom(m.world);
                  Device3D.worldViewProj.copyFrom(Device3D.global);
                  Device3D.worldViewProj.append(Device3D.viewProj);
                  ++Device3D.objectsDrawn;
                  surfaces = int(m.surfaces.length);
                  for(s = 0; s < surfaces; s++)
                  {
                     surf = m.surfaces[s];
                     if(surf.material)
                     {
                        if(surf.material.flags & Material3D.FLAG_MASK)
                        {
                           shader = surf.material as Shader3D;
                           if(shader.filters[0] is TextureMapFilter && shader.filters[0].params.mask.value[0] > 0)
                           {
                              this._depthKill.params.texture.value = shader.filters[0].params.texture.value;
                              this._depthKill.params.mask.value[0] = shader.filters[0].params.mask.value[0];
                              this._depthKill.params.ro.value[0] = shader.filters[0].params.repeat.value[0];
                              this._depthKill.params.ro.value[1] = shader.filters[0].params.repeat.value[1];
                              this._depthKill.params.ro.value[2] = shader.filters[0].params.offset.value[0];
                              this._depthKill.params.ro.value[3] = shader.filters[0].params.offset.value[1];
                              this._depthKill.programs[0].cullFace = surf.material.cullFace;
                              this._depthKill.draw(m,surf,surf.firstIndex,surf.numTriangles);
                           }
                           else
                           {
                              this._depth.programs[0].cullFace = surf.material.cullFace;
                              this._depth.draw(m,surf,surf.firstIndex,surf.numTriangles);
                           }
                        }
                        else
                        {
                           this._depth.programs[0].cullFace = surf.material.cullFace;
                           this._depth.draw(m,surf,surf.firstIndex,surf.numTriangles);
                        }
                     }
                  }
               }
               else
               {
                  m.modifier.draw(m,this._depthSkin);
               }
            }
         }
      }
      
      public function renderShadowMap(srcFactor:String = "one", destFactor:String = "zero", shadowTexture:Texture3D = null) : void
      {
         var m:Mesh3D = null;
         var surfaces:int = 0;
         var s:int = 0;
         var surf:Surface3D = null;
         var shader:Shader3D = null;
         if(!visible || !scene || !scene.context)
         {
            return;
         }
         if(!this._build)
         {
            this.build();
         }
         if(shadowTexture)
         {
            scene.context.setRenderToTexture(shadowTexture.texture,true);
            scene.context.clear();
         }
         var cam:Camera3D = this._camera || Device3D.camera;
         this._shadow.params.lightViewProj0.value = this._lightViewProjection[0];
         if(this._cascades > 1)
         {
            this._shadow.params.lightViewProj1.value = this._lightViewProjection[1];
         }
         if(this._cascades > 2)
         {
            this._shadow.params.lightViewProj2.value = this._lightViewProjection[2];
         }
         if(this._cascades > 3)
         {
            this._shadow.params.lightViewProj3.value = this._lightViewProjection[3];
         }
         this._shadowSkin.params.lightViewProj0.value = this._lightViewProjection[0];
         if(this._cascades > 1)
         {
            this._shadowSkin.params.lightViewProj1.value = this._lightViewProjection[1];
         }
         if(this._cascades > 2)
         {
            this._shadowSkin.params.lightViewProj2.value = this._lightViewProjection[2];
         }
         if(this._cascades > 3)
         {
            this._shadowSkin.params.lightViewProj2.value = this._lightViewProjection[3];
         }
         this._shadowKill.params.lightViewProj0.value = this._lightViewProjection[0];
         if(this._cascades > 1)
         {
            this._shadowKill.params.lightViewProj1.value = this._lightViewProjection[1];
         }
         if(this._cascades > 2)
         {
            this._shadowKill.params.lightViewProj2.value = this._lightViewProjection[2];
         }
         if(this._cascades > 3)
         {
            this._shadowKill.params.lightViewProj2.value = this._lightViewProjection[3];
         }
         this._dir = getDir(false,this._dir);
         this._dir.negate();
         this._shadow.params.lightDir.value[0] = this._dir.x;
         this._shadow.params.lightDir.value[1] = this._dir.y;
         this._shadow.params.lightDir.value[2] = this._dir.z;
         this._shadow.params.bias.value[0] = this._bias;
         this._shadow.params.shadowFiltering.value[0] = this.filter;
         this._shadow.params.autoFadeAtten.value[0] = this.autoFadeStrength;
         this._shadowSkin.params.lightDir.value[0] = this._dir.x;
         this._shadowSkin.params.lightDir.value[1] = this._dir.y;
         this._shadowSkin.params.lightDir.value[2] = this._dir.z;
         this._shadowSkin.params.bias.value[0] = this._bias;
         this._shadowSkin.params.shadowFiltering.value[0] = this.filter;
         this._shadowSkin.params.autoFadeAtten.value[0] = this.autoFadeStrength;
         this._shadowKill.params.lightDir.value[0] = this._dir.x;
         this._shadowKill.params.lightDir.value[1] = this._dir.y;
         this._shadowKill.params.lightDir.value[2] = this._dir.z;
         this._shadowKill.params.bias.value[0] = this._bias;
         this._shadowKill.params.shadowFiltering.value[0] = this.filter;
         this._shadowKill.params.autoFadeAtten.value[0] = this.autoFadeStrength;
         this._shadow.programs[0].sourceFactor = srcFactor;
         this._shadow.programs[0].destFactor = destFactor;
         this._shadowSkin.programs[0].sourceFactor = srcFactor;
         this._shadowSkin.programs[0].destFactor = destFactor;
         this._shadowKill.programs[0].sourceFactor = srcFactor;
         this._shadowKill.programs[0].destFactor = destFactor;
         scene.context.setScissorRectangle(cam.viewPort);
         Device3D.viewProj.copyFrom(cam.viewProjection);
         var vec:Vector.<Pivot3D> = this.receivers || scene.renderList;
         var len:int = int(vec.length);
         var offset:Number = 0;
         for(var i:int = 0; i < len; i++)
         {
            m = vec[i] as Mesh3D;
            if(!(!m || m.visible == false || !m.inView))
            {
               offset = m.receiveShadows ? 0 : 1;
               this._shadow.params.offset.value[0] = offset;
               this._shadowSkin.params.offset.value[0] = offset;
               this._shadowKill.params.offset.value[0] = offset;
               if(Object(m.modifier).constructor == Modifier)
               {
                  Device3D.global.copyFrom(m.world);
                  Device3D.worldViewProj.copyFrom(Device3D.global);
                  Device3D.worldViewProj.append(Device3D.viewProj);
                  ++Device3D.objectsDrawn;
                  surfaces = int(m.surfaces.length);
                  for(s = 0; s < surfaces; s++)
                  {
                     surf = m.surfaces[s];
                     shader = surf.material as Shader3D;
                     if(shader)
                     {
                        if(surf.material.flags & Material3D.FLAG_MASK)
                        {
                           if(shader.filters[0] is TextureMapFilter && shader.filters[0].params.mask.value[0] > 0)
                           {
                              this._shadowKill.params.texture.value = shader.filters[0].params.texture.value;
                              this._shadowKill.params.mask.value[0] = shader.filters[0].params.mask.value[0];
                              this._shadowKill.params.ro.value[0] = shader.filters[0].params.repeat.value[0];
                              this._shadowKill.params.ro.value[1] = shader.filters[0].params.repeat.value[1];
                              this._shadowKill.params.ro.value[2] = shader.filters[0].params.offset.value[0];
                              this._shadowKill.params.ro.value[3] = shader.filters[0].params.offset.value[1];
                              this._shadowKill.programs[0].cullFace = surf.material.cullFace;
                              this._shadowKill.draw(m,surf,surf.firstIndex,surf.numTriangles);
                           }
                           else
                           {
                              this._shadow.programs[0].cullFace = surf.material.cullFace;
                              this._shadow.draw(m,surf,surf.firstIndex,surf.numTriangles);
                           }
                        }
                        else
                        {
                           this._shadow.programs[0].cullFace = surf.material.cullFace;
                           this._shadow.draw(m,surf,surf.firstIndex,surf.numTriangles);
                        }
                     }
                  }
               }
               else
               {
                  m.draw(false,this._shadowSkin);
               }
            }
         }
      }
      
      public function renderDepthMap(depthTexture:Texture3D = null) : void
      {
         if(!scene || !scene.context)
         {
            return;
         }
         if(!this._build)
         {
            this.build();
         }
         var cam:Camera3D = this._camera || Device3D.camera;
         if(this._fov != cam.fieldOfView)
         {
            this.computeCorners();
         }
         depthTexture ||= this._depthTexture;
         if(!depthTexture.scene)
         {
            depthTexture.upload(scene);
         }
         scene.context.setRenderToTexture(depthTexture.texture,true);
         scene.context.clear(1,1,1,1);
         this.updateAllCorners();
         this.drawDepth(0,0,0);
         if(this._cascades > 1)
         {
            this.drawDepth(1,this._mapSize,0);
         }
         if(this._cascades > 2)
         {
            this.drawDepth(2,0,this._mapSize);
         }
         if(this._cascades > 3)
         {
            this.drawDepth(3,this._mapSize,this._mapSize);
         }
      }
   }
}

