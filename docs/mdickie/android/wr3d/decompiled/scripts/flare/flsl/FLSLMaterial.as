package flare.flsl
{
   import flare.basic.*;
   import flare.core.*;
   import flare.materials.*;
   import flare.modifiers.*;
   import flare.primitives.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.display3D.*;
   import flash.events.*;
   import flash.geom.*;
   import flash.system.*;
   import flash.utils.*;
   
   public class FLSLMaterial extends Material3D
   {
      
      public static var semantics:Array = [];
      
      public static var currentTextuesPath:String = "";
      
      semantics["WORLD_VIEW_PROJ"] = Device3D.worldViewProj;
      semantics["WORLD_VIEW"] = Device3D.worldView;
      semantics["WORLD"] = Device3D.global;
      semantics["VIEW"] = Device3D.view;
      semantics["VIEW_PROJ"] = Device3D.viewProj;
      semantics["PROJ"] = Device3D.proj;
      semantics["IWORLD"] = Device3D.invGlobal;
      semantics["CAMERA"] = Device3D.cameraGlobal;
      semantics["TARGET_TEXTURE"] = new FLSLSampler();
      semantics["SHADOW_MAP"] = new FLSLSampler();
      semantics["TIME"] = Device3D.time;
      semantics["COS_TIME"] = Device3D.cos_time;
      semantics["SIN_TIME"] = Device3D.sin_time;
      semantics["MOUSE"] = Device3D.mouse;
      semantics["CAM_POS"] = Device3D.cam;
      semantics["NEAR_FAR"] = Device3D.nearFar;
      semantics["SCREEN"] = Device3D.screen;
      semantics["RANDOM"] = Device3D.random;
      semantics["AMBIENT"] = Device3D.ambient;
      semantics["BONES"] = Device3D.bones;
      semantics["DIR_LIGHT"] = Device3D.dirLight;
      semantics["DIR_COLOR"] = Device3D.dirColor;
      semantics["POINT_LIGHT"] = Device3D.pointLight;
      semantics["POINT_COLOR"] = Device3D.pointColor;
      semantics["POSITION"] = Surface3D.POSITION;
      semantics["UV0"] = Surface3D.UV0;
      semantics["UV1"] = Surface3D.UV1;
      semantics["UV2"] = Surface3D.UV2;
      semantics["UV3"] = Surface3D.UV3;
      semantics["NORMAL"] = Surface3D.NORMAL;
      semantics["TANGENT"] = Surface3D.TANGENT;
      semantics["BITANGENT"] = Surface3D.BITANGENT;
      semantics["PARTICLE"] = Surface3D.PARTICLE;
      semantics["SKIN_WEIGHTS"] = Surface3D.SKIN_WEIGHTS;
      semantics["SKIN_INDICES"] = Surface3D.SKIN_INDICES;
      semantics["COLOR0"] = Surface3D.COLOR0;
      semantics["COLOR1"] = Surface3D.COLOR1;
      semantics["COLOR2"] = Surface3D.COLOR2;
      semantics["TARGET_POSITION"] = Surface3D.TARGET_POSITION;
      semantics["TARGET_NORMAL"] = Surface3D.TARGET_NORMAL;
      
      private static var input:int = 0;
      
      while(input < 15)
      {
         semantics["INPUT" + input] = input;
         var currentTextuesPath:int = int(input + 1);
         input = currentTextuesPath;
      }
      
      private var _programs:Vector.<FLSLProgram>;
      
      private var _techniqueName:String;
      
      private var _techniqueNames:Array = [];
      
      private var _compiledTechniques:Array;
      
      private var _byteCode:ByteArray;
      
      private var _useWorldView:Boolean;
      
      private var _useInv:Boolean;
      
      private var _scope:FLSLShader;
      
      public var params:Dictionary;
      
      private var _copmileAllTechniques:Boolean = false;
      
      public var source:String;
      
      public function FLSLMaterial(name:String = "", byteCode:ByteArray = null, techniqueName:String = null, compileAll:Boolean = false)
      {
         super(name);
         this._copmileAllTechniques = compileAll;
         this.techniqueName = techniqueName;
         this.byteCode = byteCode;
         this.build();
      }
      
      override public function dispose() : void
      {
         var prg:FLSLProgram = null;
         if(this._programs)
         {
            for each(prg in this._programs)
            {
               prg.dispose();
            }
         }
         this._programs = null;
         this._byteCode = null;
         this._scope = null;
         super.dispose();
      }
      
      public function set techniqueName(value:String) : void
      {
         this._techniqueName = value;
      }
      
      public function get techniqueName() : String
      {
         return this._techniqueName;
      }
      
      public function setTechnique(name:String = null) : void
      {
         this._techniqueName = name;
         if(!name)
         {
            this._programs = this._compiledTechniques[this._techniqueNames[0]];
         }
         else if(this._compiledTechniques)
         {
            this.programs = this._compiledTechniques[name];
         }
         Device3D.lastMaterial = null;
         if(!this._programs)
         {
            this._programs = NullMaterial.programs;
         }
      }
      
      public function set byteCode(value:ByteArray) : void
      {
         this._byteCode = value;
         if(Boolean(value) && value.length == 0)
         {
            return;
         }
         if(!value)
         {
            this.programs = null;
            this.params = null;
            this._scope = null;
            return;
         }
         this._scope = new FLSLShader(name);
         this._scope.bind(value);
         this._techniqueNames = this._scope.getTechniqueNames();
         this.params = this._scope.params;
      }
      
      public function get byteCode() : ByteArray
      {
         return this._byteCode;
      }
      
      public function rebuild() : void
      {
         this._programs = null;
         this.build();
      }
      
      public function build() : void
      {
         var passes:int = 0;
         var i:int = 0;
         var name:String = null;
         var s:Scene3D = null;
         if(!this._scope)
         {
            return;
         }
         if(this._programs)
         {
            return;
         }
         if(this._copmileAllTechniques)
         {
            this._compiledTechniques = [];
            for each(name in this._techniqueNames)
            {
               this._programs = new Vector.<FLSLProgram>();
               passes = this._scope.getPasses(name);
               for(i = 0; i < passes; i++)
               {
                  this._scope.init(i);
                  this._scope.call(name);
                  this._programs.push(FLSLEngine.build());
               }
               this._compiledTechniques[name] = this._programs;
            }
            this.programs = this._compiledTechniques[this._techniqueNames[0]];
         }
         else
         {
            this._programs = new Vector.<FLSLProgram>();
            passes = this._scope.getPasses(this.techniqueName);
            for(i = 0; i < passes; i++)
            {
               this._scope.init(i);
               this._scope.call(this.techniqueName);
               this._programs.push(FLSLEngine.build());
            }
            this.programs = this._programs;
         }
         if(scene)
         {
            s = scene;
            download();
            upload(s);
         }
         dispatchEvent(new Event(Event.CHANGE));
      }
      
      public function get programs() : Vector.<FLSLProgram>
      {
         return this._programs;
      }
      
      public function set programs(value:Vector.<FLSLProgram>) : void
      {
         var prg:FLSLProgram = null;
         var input:FLSLInput = null;
         var param:FLSLParam = null;
         var matrix:FLSLMatrix = null;
         var i:int = 0;
         this._programs = value;
         if(!this._programs)
         {
            return;
         }
         for(var p:int = 0; p < this._programs.length; p++)
         {
            prg = this._programs[p];
            for each(input in prg.inputs)
            {
               input.attribute = this.getSemantic(input.semantic);
            }
            for each(param in prg.params)
            {
               if(param.semantic)
               {
                  param.value = this.getSemantic(param.semantic);
               }
            }
            for each(matrix in prg.matrix)
            {
               if(matrix.semantic)
               {
                  matrix.value = this.getSemantic(matrix.semantic);
               }
            }
            for(i = 0; i < prg.samplers.length; i++)
            {
               if(prg.samplers[i].semantic)
               {
                  prg.samplers[i] = this.getSemantic(prg.samplers[i].semantic);
               }
            }
         }
      }
      
      override protected function context3DEvent(e:Event = null) : void
      {
         var p:Vector.<FLSLProgram> = null;
         if(!this._programs)
         {
            this.build();
         }
         if(!this._programs || this._programs.length == 0)
         {
            this._programs = NullMaterial.programs;
         }
         if(this._copmileAllTechniques)
         {
            for each(p in this._compiledTechniques)
            {
               this.uploadPrograms(p);
            }
            this._programs = this._compiledTechniques[this._techniqueNames[0]];
         }
         else
         {
            this.uploadPrograms(this._programs);
         }
      }
      
      private function uploadPrograms(programs:Vector.<FLSLProgram>) : void
      {
         var prg:FLSLProgram = null;
         var p:int = 0;
         var sampler:FLSLSampler = null;
         var libTexture:Texture3D = null;
         var errText:String = null;
         for(p = 0; p < programs.length; p++)
         {
            prg = programs[p];
            for each(sampler in prg.samplers)
            {
               if(sampler.semantic)
               {
                  sampler.value = this.getSemantic(sampler.semantic);
               }
               if(!sampler.value)
               {
                  if(sampler.request)
                  {
                     libTexture = scene.library.getItem(sampler.request) as Texture3D;
                     if(Boolean(libTexture) && libTexture.typeMode == sampler.type)
                     {
                        sampler.value = libTexture;
                     }
                     else
                     {
                        sampler.value = new Texture3D(currentTextuesPath + sampler.request,sampler.optimizeForRenderToTexture,sampler.format,sampler.type);
                     }
                     scene.library.addItem(sampler.request,sampler.value);
                  }
                  else if(sampler.width > 0 && sampler.height > 0)
                  {
                     sampler.value = new Texture3D(new Point(sampler.width,sampler.height),sampler.optimizeForRenderToTexture,sampler.format,sampler.type);
                  }
                  else
                  {
                     sampler.value = new Texture3D(Device3D.nullBitmapData,sampler.optimizeForRenderToTexture,sampler.format,sampler.type);
                  }
               }
               sampler.value.filterMode = sampler.filter;
               sampler.value.mipMode = sampler.mip;
               sampler.value.wrapMode = sampler.wrap;
               sampler.value.typeMode = sampler.type;
               sampler.value.format = sampler.format;
               sampler.value.bias = sampler.bias;
               sampler.value.options = sampler.options;
               sampler.value.upload(scene);
            }
         }
         for(p = 0; p < programs.length; p++)
         {
            try
            {
               prg = programs[p];
               if(prg.program)
               {
                  prg.program.dispose();
               }
               prg.program = scene.context.createProgram();
               prg.program.upload(prg.vertexBytes,prg.fragmentBytes);
            }
            catch(e:*)
            {
               errText = FLSLDisassembler.print(prg.vertexBytes,prg.fragmentBytes) + "\n[Material " + name + "] : " + e;
               trace(errText);
               programs[p] = NullMaterial.programs[0];
               prg = programs[p];
               prg.program = scene.context.createProgram();
               prg.program.upload(prg.vertexBytes,prg.fragmentBytes);
               if(Capabilities.isDebugger && scene.context.enableErrorChecking)
               {
                  throw name + ": " + e;
               }
               dispatchEvent(new TextEvent("buildError",false,false,errText));
            }
            this.programs = programs;
         }
      }
      
      override public function clone() : Material3D
      {
         var p:* = undefined;
         var c:FLSLMaterial = new FLSLMaterial(name);
         c.techniqueName = this.techniqueName;
         c.byteCode = this.byteCode;
         for(p in this.params)
         {
            if(this.params[p].value)
            {
               if(this.params[p] is FLSLSampler || this.params[p] is FLSLMatrix)
               {
                  c.params[p].value = this.params[p].value;
               }
               else
               {
                  c.params[p].value = this.params[p].value.concat();
               }
            }
         }
         return c;
      }
      
      override public function validate(surf:Surface3D) : Boolean
      {
         var prg:FLSLProgram = null;
         var i:int = 0;
         var input:FLSLInput = null;
         var surface:Surface3D = null;
         var colors:Surface3D = null;
         var length:int = 0;
         var vector:Vector.<Number> = null;
         var uvs:Surface3D = null;
         var e:int = 0;
         var replaceAttrib:Function = function(input:FLSLInput, i:int):void
         {
            surf.offset[input.attribute] = surf.offset[i];
            surf.format[input.attribute] = surf.format[i];
         };
         for each(prg in this.programs)
         {
            for(i = 0; i < prg.inputs.length; i++)
            {
               input = prg.inputs[i];
               surface = surf.sources[input.attribute] || surf;
               if(surface.offset[input.attribute] == -1)
               {
                  switch(input.attribute)
                  {
                     case Surface3D.UV0:
                     case Surface3D.UV1:
                     case Surface3D.UV2:
                     case Surface3D.UV3:
                        if(surf.offset[Surface3D.UV3] != -1)
                        {
                           replaceAttrib(input,Surface3D.UV3);
                        }
                        else if(surf.offset[Surface3D.UV2] != -1)
                        {
                           replaceAttrib(input,Surface3D.UV2);
                        }
                        else if(surf.offset[Surface3D.UV1] != -1)
                        {
                           replaceAttrib(input,Surface3D.UV1);
                        }
                        else if(surf.offset[Surface3D.UV0] != -1)
                        {
                           replaceAttrib(input,Surface3D.UV0);
                        }
                        else
                        {
                           uvs = new Surface3D("uvs : " + surface.name);
                           uvs.addVertexData(input.attribute,2,new Vector.<Number>(surf.vertexVector.length / surf.sizePerVertex * 2));
                           surf.sources[input.attribute] = uvs;
                        }
                        break;
                     case Surface3D.TANGENT:
                     case Surface3D.BITANGENT:
                        Surface3DUtils.buildTangentsAndBitangents(surf);
                        break;
                     case Surface3D.COLOR0:
                     case Surface3D.COLOR1:
                     case Surface3D.COLOR2:
                        colors = new Surface3D("colors : " + surface.name);
                        length = surf.vertexVector.length / surf.sizePerVertex * 3;
                        vector = new Vector.<Number>(length);
                        e = 0;
                        while(e < length)
                        {
                           vector[e] = 0;
                           e++;
                        }
                        colors.addVertexData(input.attribute,3);
                        colors.vertexVector = vector;
                        surf.format[input.attribute] = input.format;
                        surf.sources[input.attribute] = colors;
                  }
                  surface = surf.sources[input.attribute] || surf;
                  if(surface.offset[input.attribute] == -1)
                  {
                     throw "WARNING: Missing buffer: " + input.toString() + " (" + input.attribute + ") in material: " + name;
                  }
               }
            }
         }
         return true;
      }
      
      override public function draw(pivot:Pivot3D, surf:Surface3D, firstIndex:int = 0, count:int = -1) : void
      {
         var i:* = 0;
         var len:int = 0;
         var prg:FLSLProgram = null;
         var inputs:Vector.<FLSLInput> = null;
         var matrix:Vector.<FLSLMatrix> = null;
         var params:Vector.<FLSLParam> = null;
         var surface:Surface3D = null;
         var samplers:Vector.<FLSLSampler> = null;
         var t:FLSLInput = null;
         var s:Surface3D = null;
         var p:FLSLParam = null;
         var m:FLSLMatrix = null;
         if(!this._programs)
         {
            return;
         }
         if(!scene)
         {
            upload(pivot.scene);
         }
         if(!surf.scene)
         {
            surf.upload(scene);
         }
         var context:Context3D = scene.context;
         Device3D.context = context;
         if(this._useWorldView)
         {
            Device3D.worldView.copyFrom(Device3D.global);
            Device3D.worldView.append(Device3D.view);
         }
         if(this._useInv)
         {
            Device3D.invGlobal.copyFrom(pivot.invWorld);
         }
         for(var n:int = 0; n < this._programs.length; n++)
         {
            prg = this._programs[n];
            inputs = prg.inputs;
            matrix = prg.matrix;
            params = prg.params;
            surface = prg.surface ? prg.surface.value : surf;
            samplers = prg.samplers;
            if(Boolean(prg.target) && Boolean(prg.target.value))
            {
               if(!prg.target.value.scene)
               {
                  prg.target.value.upload(scene);
               }
               context.setRenderToTexture(prg.target.value.texture);
               context.clear();
            }
            if(Device3D.lastMaterial != this)
            {
               i = 0;
               len = int(samplers.length);
               while(i < len)
               {
                  if(!samplers[i].value.scene)
                  {
                     samplers[i].value.upload(scene);
                  }
                  if(!samplers[i].value.loaded)
                  {
                     Device3D.usedSamples = len > Device3D.usedSamples ? len : Device3D.usedSamples;
                     Device3D.lastMaterial = null;
                     return;
                  }
                  Device3D.setTextureAt(i,samplers[i].value.texture);
                  i++;
               }
               while(i < Device3D.usedSamples)
               {
                  Device3D.setTextureAt(i++,null);
               }
               Device3D.usedSamples = len;
               if(!prg.program)
               {
                  prg.program = context.createProgram();
                  prg.program.upload(prg.vertexBytes,prg.fragmentBytes);
               }
               Device3D.setProgram(prg.program);
               if(Device3D.ignoreStates == false || n > 0)
               {
                  if(prg.colorMask)
                  {
                     context.setColorMask(prg.colorMask[0],prg.colorMask[1],prg.colorMask[2],prg.colorMask[3]);
                  }
                  if(prg.scissor)
                  {
                     context.setScissorRectangle(prg.scissor);
                  }
                  if(!Device3D.invertCullFace)
                  {
                     Device3D.setCulling(prg.cullFace);
                  }
                  else if(prg.cullFace == Context3DTriangleFace.BACK)
                  {
                     Device3D.setCulling(Context3DTriangleFace.FRONT);
                  }
                  else if(prg.cullFace == Context3DTriangleFace.FRONT)
                  {
                     Device3D.setCulling(Context3DTriangleFace.BACK);
                  }
                  else
                  {
                     Device3D.setCulling(Context3DTriangleFace.NONE);
                  }
                  Device3D.setDepthTest(prg.depthWrite,prg.depthCompare);
                  Device3D.setBlendFactors(prg.sourceFactor,prg.destFactor);
               }
               if(prg.colorMask)
               {
                  context.setColorMask(prg.colorMask[0],prg.colorMask[1],prg.colorMask[2],prg.colorMask[3]);
               }
            }
            i = 0;
            len = int(inputs.length);
            while(i < len)
            {
               t = inputs[i];
               s = surface.sources[t.attribute] || surface;
               s = s.instanceOf || s;
               if(!s.scene)
               {
                  s.upload(scene);
               }
               context.setVertexBufferAt(i,s.vertexBuffer,s.offset[t.attribute],s.format[t.attribute]);
               i++;
            }
            while(i < Device3D.usedBuffers)
            {
               context.setVertexBufferAt(i++,null);
            }
            Device3D.usedBuffers = len;
            i = 0;
            len = int(params.length);
            while(i < len)
            {
               p = params[i];
               context.setProgramConstantsFromVector(prg.pTarget[i],prg.pOffset[i],p.value);
               i++;
            }
            context.setProgramConstantsFromVector(Context3DProgramType.VERTEX,0,prg.vertexConstants);
            context.setProgramConstantsFromVector(Context3DProgramType.FRAGMENT,0,prg.fragmentConstants);
            i = 0;
            len = int(matrix.length);
            while(i < len)
            {
               m = matrix[i];
               context.setProgramConstantsFromMatrix(prg.mTarget[i],prg.mOffset[i],m.value,true);
               i++;
            }
            if(count != -1)
            {
               Device3D.trianglesDrawn += count;
            }
            else
            {
               Device3D.trianglesDrawn += surface.numTriangles;
            }
            ++Device3D.drawCalls;
            context.drawTriangles(surface.indexBuffer,firstIndex,count);
            if(prg.target)
            {
               scene.context.setRenderToBackBuffer();
            }
            if(prg.colorMask)
            {
               context.setColorMask(true,true,true,true);
            }
            Device3D.lastMaterial = null;
         }
         if(n == 0)
         {
            Device3D.lastMaterial = this;
         }
      }
      
      public function getTechniqueNames() : Array
      {
         return this._techniqueNames;
      }
      
      private function getSemantic(semantic:String) : *
      {
         if(semantics[semantic] == undefined)
         {
            throw new Error("Semantic \'" + semantic + "\' is not defined..");
         }
         if(semantics[semantic] == null)
         {
            throw new Error("Semantic \'" + semantic + "\' has null values.");
         }
         if(semantic == "WORLD_VIEW")
         {
            this._useWorldView = true;
         }
         if(semantic == "IWORLD")
         {
            this._useInv = true;
         }
         return semantics[semantic];
      }
   }
}

