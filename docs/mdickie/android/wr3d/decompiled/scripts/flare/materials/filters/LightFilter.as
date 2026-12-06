package flare.materials.filters
{
   import flare.basic.*;
   import flare.core.*;
   import flare.flsl.*;
   import flare.system.*;
   import flash.display.*;
   import flash.display3D.*;
   import flash.geom.*;
   import flash.utils.*;
   
   public class LightFilter extends FLSLFilter
   {
      
      private static var flsl:Class = LightFilter_flsl;
      
      private static var data:ByteArray = new flsl();
      
      private static var DiskFilter:Class = LightFilter_DiskFilter;
      
      public static var lightSamples:int = 128;
      
      public static var lightSamplesRate:int = 4;
      
      public static const LINEAR:String = "linear";
      
      public static const SAMPLED:String = "sampled";
      
      public static const PER_VERTEX:String = "perVertex";
      
      public static const PHONG:String = "phong";
      
      public static const NO_LIGHTS:String = "noLights";
      
      public var defaultLight:Light3D = new Light3D("Default Light",Light3D.DIRECTIONAL);
      
      public var ambientColor:Vector3D = new Vector3D(0.23,0.23,0.23,1);
      
      public var list:Vector.<Light3D> = new Vector.<Light3D>();
      
      private var _temp:Vector3D = new Vector3D();
      
      private var _intensity:Number = 1;
      
      private var _saturation:Number = 5;
      
      private var _maxPointLights:int = 0;
      
      private var _maxDirectionalLights:int = 1;
      
      private var _dirLight:Vector.<Number> = Device3D.dirLight;
      
      private var _dirColor:Vector.<Number> = Device3D.dirColor;
      
      private var _pointLight:Vector.<Number> = Device3D.pointLight;
      
      private var _pointColor:Vector.<Number> = Device3D.pointColor;
      
      private var _pDirLight:FLSLParam;
      
      private var _pDirColor:FLSLParam;
      
      private var _pPointLight:FLSLParam;
      
      private var _pPointColor:FLSLParam;
      
      private var _texturePoint:Point = new Point();
      
      private var _textureRect:Rectangle = new Rectangle(0,0,lightSamples,lightSamplesRate * 8);
      
      private var _texture:Texture3D;
      
      private var _textureOffset:FLSLParam = new FLSLParam(new Vector.<Number>(8),2);
      
      private var _diskFilter:FLSLMaterial;
      
      private var _filterMapTexture:Texture3D;
      
      private var _shadowMapTexture:Texture3D;
      
      public var enableShadowsFiltering:Boolean = true;
      
      public var shadowsFiltering:Number = 10;
      
      public var projectors:Vector.<ShadowProjector3D>;
      
      public var enableRenderShadows:Boolean = true;
      
      public var scene:Scene3D;
      
      public function LightFilter(techniqueName:String = "sampled", maxPointLights:int = 0, maxDirectionalLights:int = 1, useDefaultLights:Boolean = false)
      {
         super(data,null,techniqueName);
         if(!useDefaultLights)
         {
            this._dirLight = new Vector.<Number>(4);
            this._dirColor = new Vector.<Number>(4);
            this._pointLight = new Vector.<Number>(0);
            this._pointColor = new Vector.<Number>(0);
         }
         this._maxPointLights = maxPointLights;
         this._maxDirectionalLights = maxDirectionalLights;
         this._texture = new Texture3D(new BitmapData(this._textureRect.width,this._textureRect.height,true,0));
         this._texture.mipMode = Texture3D.MIP_NONE;
         this._texture.filterMode = Texture3D.FILTER_NEAREST;
         this._texture.wrapMode = Texture3D.WRAP_CLAMP;
         this._pDirLight = new FLSLParam(this._dirLight,this._maxDirectionalLights);
         this._pDirColor = new FLSLParam(this._dirColor,this._maxDirectionalLights);
         this._pPointLight = new FLSLParam(this._pointLight,this._maxPointLights);
         this._pPointColor = new FLSLParam(this._pointColor,this._maxPointLights);
         this._pPointLight.name = "pointLight";
         this._pPointColor.name = "pointColor";
         this._pDirLight.name = "dirLight";
         this._pDirColor.name = "dirColor";
         this.defaultLight.infinite = true;
         this.defaultLight.color.setTo(0.75,0.75,0.75);
         params.ambient.value = new Vector.<Number>(4);
         params.samples.value = this._texture;
         params.gamma.value = Vector.<Number>([1,1,1,1]);
         params.enableFog.value = Vector.<Number>([0,0,0,0]);
         params.fogRange.value = Vector.<Number>([0,1000,0,0]);
         params.fogColor.value = Vector.<Number>([0.1,0.2,0.3,1]);
         for(var i:int = 0; i < 8; i++)
         {
            this._textureOffset.value[i] = i / 8 + 0.1;
         }
      }
      
      public function setGamma(r:Number = 2.2, g:Number = 2.2, b:Number = 2.2) : void
      {
         var prev:Number = Number(params.gamma.value[0]);
         params.gamma.value = Vector.<Number>([1 / r,1 / g,1 / b,1]);
         if(prev == 1 && r != 1 || prev != 1 && r == 1)
         {
            build();
         }
      }
      
      public function setFogProperties(enabled:Boolean = true, near:Number = 0, far:Number = 1000, r:Number = 0.1, g:Number = 0.2, b:Number = 0.3, a:Number = 1) : void
      {
         var prev:Boolean = params.enableFog.value[0] == 1 ? true : false;
         params.enableFog.value = Vector.<Number>([enabled ? 1 : 0]);
         params.fogRange.value = params.fogRange.value || new Vector.<Number>(4,true);
         params.fogRange.value[0] = near;
         params.fogRange.value[1] = far - near;
         params.fogColor.value = params.fogColor.value || new Vector.<Number>(4,true);
         params.fogColor.value[0] = r;
         params.fogColor.value[1] = g;
         params.fogColor.value[2] = b;
         params.fogColor.value[3] = a;
         if(prev != enabled)
         {
            build();
         }
      }
      
      public function dispose() : void
      {
         if(this._shadowMapTexture)
         {
            this._shadowMapTexture.dispose();
         }
         this.projectors = null;
         this._texture.dispose();
      }
      
      override public function process(scope:FLSLShader) : void
      {
         var i:int = 0;
         var dirLight:uint = 0;
         var dirColor:uint = 0;
         var pointLight:uint = 0;
         var pointColor:uint = 0;
         var offsets:uint = 0;
         if(techniqueName == NO_LIGHTS)
         {
            return;
         }
         if(this._maxDirectionalLights)
         {
            dirLight = scope.createRegisterFromParam(this._pDirLight);
            dirColor = scope.createRegisterFromParam(this._pDirColor);
         }
         if(this._maxPointLights)
         {
            pointLight = scope.createRegisterFromParam(this._pPointLight);
            pointColor = scope.createRegisterFromParam(this._pPointColor);
         }
         for(i = 0; i < this._maxDirectionalLights; i++)
         {
            scope.call(techniqueName + ".directional",[scope.getRegister(dirLight,"xyz",i),scope.getRegister(dirColor,"xyz",i)]);
         }
         if(techniqueName == SAMPLED)
         {
            offsets = scope.createRegisterFromParam(this._textureOffset);
            for(i = 0; i < this._maxPointLights; i++)
            {
               scope.call(techniqueName + ".point",[scope.getRegister(pointLight,"xyzw",i),scope.getRegister(offsets,"xyzw".charAt(i % 4),i / 4)]);
            }
         }
         else
         {
            for(i = 0; i < this._maxPointLights; i++)
            {
               scope.call(techniqueName + ".point",[scope.getRegister(pointLight,"xyzw",i),scope.getRegister(pointColor,"xyzw",i)]);
            }
         }
         if(!scope.outputFragment)
         {
            scope.outputFragment = scope.call("flare.undefined");
         }
         scope.outputFragment = scope.call(techniqueName + ".blend",[scope.outputFragment]);
      }
      
      public function set cubeMap(value:Texture3D) : void
      {
         if(!params.cube.value)
         {
            params.cube.value = value;
            if(value)
            {
               build();
            }
         }
         else
         {
            params.cube.value = value;
            if(!value)
            {
               build();
            }
         }
      }
      
      public function get cubeMap() : Texture3D
      {
         return params.cube.value;
      }
      
      public function get filterMapTexture() : Texture3D
      {
         return this._filterMapTexture;
      }
      
      public function set filterMapTexture(value:Texture3D) : void
      {
         this._filterMapTexture = value;
      }
      
      public function get shadowMapTexture() : Texture3D
      {
         return this._shadowMapTexture;
      }
      
      public function set shadowMapTexture(value:Texture3D) : void
      {
         if(Boolean(value) && Boolean(value.request is Point == false) && value.request is Rectangle == false)
         {
            throw "Shadow map value should be a dynamic texture.";
         }
         params.enableShadowMap.value = Vector.<Number>([value ? 1 : 0]);
         FLSLMaterial.semantics["SHADOW_MAP"].value = value;
         if(value != this._shadowMapTexture)
         {
            if(this._shadowMapTexture)
            {
               this._shadowMapTexture.dispose();
               this._shadowMapTexture = null;
            }
            if(this._filterMapTexture)
            {
               this._filterMapTexture.dispose();
               this._filterMapTexture = null;
            }
            if(this._diskFilter)
            {
               this._diskFilter.dispose();
               this._diskFilter = null;
            }
            this._shadowMapTexture = value;
            if(this._shadowMapTexture)
            {
               this._shadowMapTexture.upload(this.scene);
            }
            build();
         }
      }
      
      public function get maxPointLights() : int
      {
         return this._maxPointLights;
      }
      
      public function set maxPointLights(value:int) : void
      {
         if(value != this._maxPointLights)
         {
            this._maxPointLights = value;
            this._pPointLight = new FLSLParam(this._pointLight,this._maxPointLights);
            this._pPointColor = new FLSLParam(this._pointColor,this._maxPointLights);
            this._pPointLight.name = "pointLight";
            this._pPointColor.name = "pointColor";
            build();
         }
      }
      
      public function get maxDirectionalLights() : int
      {
         return this._maxDirectionalLights;
      }
      
      public function set maxDirectionalLights(value:int) : void
      {
         if(value != this._maxDirectionalLights)
         {
            this._maxDirectionalLights = value;
            this._pDirLight = new FLSLParam(this._dirLight,this._maxDirectionalLights);
            this._pDirColor = new FLSLParam(this._dirColor,this._maxDirectionalLights);
            this._pDirLight.name = "dirLight";
            this._pDirColor.name = "dirColor";
            build();
         }
      }
      
      public function get texture() : Texture3D
      {
         return this._texture;
      }
      
      private function setPointLight(l:Light3D, index:int) : void
      {
         index *= 4;
         if(l)
         {
            l.world.copyColumnTo(3,this._temp);
            this._pointLight[index + 0] = this._temp.x;
            this._pointLight[index + 1] = this._temp.y;
            this._pointLight[index + 2] = this._temp.z;
            this._pointLight[index + 3] = l.radius * l.radius;
            this._pointColor[index + 0] = l.color.x * l.multiplier;
            this._pointColor[index + 1] = l.color.y * l.multiplier;
            this._pointColor[index + 2] = l.color.z * l.multiplier;
            this._pointColor[index + 3] = l.infinite ? 1 : 0;
         }
         else
         {
            this._pointColor[index + 0] = 0;
            this._pointColor[index + 1] = 0;
            this._pointColor[index + 2] = 0;
            this._pointColor[index + 3] = 0;
         }
      }
      
      private function setDirLight(l:Light3D, index:int) : void
      {
         index *= 4;
         if(l)
         {
            l.world.copyColumnTo(2,this._temp);
            this._temp.normalize();
            this._dirLight[index + 0] = -this._temp.x;
            this._dirLight[index + 1] = -this._temp.y;
            this._dirLight[index + 2] = -this._temp.z;
            this._dirLight[index + 3] = 0;
            this._dirColor[index + 0] = l.color.x * l.multiplier;
            this._dirColor[index + 1] = l.color.y * l.multiplier;
            this._dirColor[index + 2] = l.color.z * l.multiplier;
            this._dirColor[index + 3] = 0;
         }
         else
         {
            this._dirColor[index + 0] = 0;
            this._dirColor[index + 1] = 0;
            this._dirColor[index + 2] = 0;
            this._dirColor[index + 3] = 0;
         }
      }
      
      private function sortLightsFunction(a:Light3D, b:Light3D) : int
      {
         if(a.priority > b.priority)
         {
            return 1;
         }
         if(a.priority < b.priority)
         {
            return -1;
         }
         return 0;
      }
      
      private function sort(data:Vector.<Light3D>) : void
      {
         var i:int = 0;
         var j:* = 0;
         var e:* = 0;
         var priority:int = 0;
         var pivot:Light3D = null;
         var left:int = 0;
         var right:int = data.length - 1;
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
               var _loc9_:Number;
               data[_loc9_ = e--] = data[j--];
            }
            data[e] = pivot;
            i++;
         }
      }
      
      public function update() : void
      {
         var light:Light3D = null;
         var point:* = 0;
         var directional:* = 0;
         for each(light in this.list)
         {
            if(light.visible)
            {
               light.draw(false);
            }
         }
         this.sort(this.list);
         params.ambient.value[0] = this.ambientColor.x;
         params.ambient.value[1] = this.ambientColor.y;
         params.ambient.value[2] = this.ambientColor.z;
         params.ambient.value[3] = 1;
         Device3D.ambient[0] = this.ambientColor.x;
         Device3D.ambient[1] = this.ambientColor.y;
         Device3D.ambient[2] = this.ambientColor.z;
         Device3D.ambient[3] = 1;
         if(techniqueName == SAMPLED && Boolean(this._maxPointLights))
         {
            this._texture.upload(this.scene);
            this._texture.bitmapData.lock();
            this._texture.bitmapData.fillRect(this._textureRect,0);
            this._texturePoint.y = 0;
         }
         if(Boolean(this.defaultLight) && this.defaultLight.visible)
         {
            this.defaultLight.world = Device3D.camera.world;
            if(this._maxDirectionalLights)
            {
               this.setDirLight(this.defaultLight,directional++);
            }
            else if(this._maxPointLights)
            {
               this.setPointLight(this.defaultLight,point++);
            }
         }
         for each(light in this.list)
         {
            if(light.visible != false)
            {
               if(light.type == Light3D.DIRECTIONAL)
               {
                  if(directional < this._maxDirectionalLights)
                  {
                     this.setDirLight(light,directional++);
                  }
               }
               else if(light.type == Light3D.POINT)
               {
                  if(point < this._maxPointLights)
                  {
                     if(techniqueName == SAMPLED)
                     {
                        this._texturePoint.y = point * lightSamplesRate;
                        this._texture.bitmapData.copyPixels(light.sample,this._textureRect,this._texturePoint);
                     }
                     this.setPointLight(light,point++);
                  }
               }
            }
         }
         while(point < this._maxPointLights)
         {
            this.setPointLight(null,point++);
         }
         while(directional < this._maxDirectionalLights)
         {
            this.setDirLight(null,directional++);
         }
         if(techniqueName == SAMPLED && Boolean(this._maxPointLights))
         {
            if(!this._texture.scene)
            {
               this._texture.upload(this.scene);
            }
            this._texture.bitmapData.unlock();
            this._texture.uploadTexture();
         }
      }
      
      public function renderShadows() : Boolean
      {
         var pvCount:int = 0;
         var i:int = 0;
         var sizeX:Number = NaN;
         var sizeY:Number = NaN;
         var debug:Boolean = false;
         if(!this.projectors || !this.projectors.length)
         {
            if(this._shadowMapTexture)
            {
               this.shadowMapTexture = null;
            }
            return false;
         }
         if(!this.enableRenderShadows)
         {
            return false;
         }
         for(i = 0; i < this.projectors.length; i++)
         {
            if(this.projectors[i].visible)
            {
               pvCount++;
            }
         }
         if(pvCount == 0)
         {
            return false;
         }
         for(i = 0; i < this.projectors.length; i++)
         {
            this.projectors[i].renderDepthMap();
            if(this.projectors[i].debug)
            {
               debug = true;
            }
         }
         if(!this._shadowMapTexture)
         {
            this.shadowMapTexture = new Texture3D(new Rectangle(0,0,2048,1024));
         }
         if(this.enableShadowsFiltering)
         {
            if(!this._filterMapTexture)
            {
               this._filterMapTexture = new Texture3D(this._shadowMapTexture.request,true);
            }
            if(!this._diskFilter)
            {
               this._diskFilter = new FLSLMaterial("diskFilter",new DiskFilter());
               this._diskFilter.params.texture.value = this._filterMapTexture;
               this._diskFilter.upload(this.scene);
            }
            if(!this._filterMapTexture.scene)
            {
               this._filterMapTexture.upload(this.scene);
            }
            this.scene.context.setRenderToTexture(this._filterMapTexture.texture,true);
         }
         else
         {
            if(this._filterMapTexture)
            {
               this._filterMapTexture.dispose();
               this._filterMapTexture = null;
            }
            if(this._diskFilter)
            {
               this._diskFilter.dispose();
               this._diskFilter = null;
            }
            if(!this._shadowMapTexture.scene)
            {
               this._shadowMapTexture.upload(this.scene);
            }
            this.scene.context.setRenderToTexture(this._shadowMapTexture.texture,true);
         }
         this.scene.context.clear(1,1,1,1);
         if(pvCount > 1)
         {
            this.scene.context.setColorMask(false,false,false,true);
            this.projectors[0].renderShadowMap();
            this.scene.context.setColorMask(true,true,true,false);
            for(i = 0; i < this.projectors.length; i++)
            {
               this.projectors[i].renderShadowMap(Context3DBlendFactor.DESTINATION_COLOR,Context3DBlendFactor.SOURCE_COLOR);
            }
         }
         else
         {
            this.scene.context.setColorMask(true,true,true,true);
            if(!debug)
            {
               for(i = 0; i < this.projectors.length; i++)
               {
                  this.projectors[i].renderShadowMap(Context3DBlendFactor.ONE,Context3DBlendFactor.ZERO);
               }
            }
            else
            {
               this.projectors[0].renderShadowMap(Context3DBlendFactor.ONE,Context3DBlendFactor.ZERO);
            }
         }
         if(this.enableShadowsFiltering)
         {
            if(!this._shadowMapTexture.scene)
            {
               this._shadowMapTexture.upload(this.scene);
            }
            sizeX = this._shadowMapTexture.request is Point ? Number(this._shadowMapTexture.request.x) : Number(this._shadowMapTexture.request.width);
            sizeY = this._shadowMapTexture.request is Point ? Number(this._shadowMapTexture.request.y) : Number(this._shadowMapTexture.request.height);
            this._diskFilter.params.texel.value[0] = this.shadowsFiltering / sizeX;
            this._diskFilter.params.texel.value[1] = this.shadowsFiltering / sizeY;
            this.scene.context.setRenderToTexture(this._shadowMapTexture.texture,true);
            this.scene.context.clear(1,1,1,1);
            this.scene.drawQuadTexture(null,0,0,1,1,this._diskFilter);
         }
         this.scene.context.setColorMask(true,true,true,true);
         return true;
      }
   }
}

