package flare.loaders
{
   import deng.fzip.*;
   import flare.basic.*;
   import flare.core.*;
   import flare.flsl.*;
   import flare.materials.*;
   import flare.materials.filters.*;
   import flare.modifiers.*;
   import flare.physics.colliders.*;
   import flare.primitives.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.display.*;
   import flash.display3D.*;
   import flash.events.*;
   import flash.geom.*;
   import flash.net.*;
   import flash.utils.*;
   
   public class ZF3DLoader extends Pivot3D implements ILibraryExternalItem
   {
      
      private static const MAX_INDEX:int = 524287;
      
      private static const MAX_VERTEX:int = 65536;
      
      internal var version:int;
      
      internal var magic:String;
      
      internal var resourcesPath:String = "";
      
      public var activeCamera:Camera3D;
      
      private var _parent:Pivot3D;
      
      private var _bytesTotal:uint;
      
      private var _bytesLoaded:uint;
      
      private var _loaded:Boolean;
      
      private var _xml:XML;
      
      private var _request:*;
      
      private var _stream:URLStream;
      
      private var _library:Library3D;
      
      private var _nodes:Dictionary = new Dictionary();
      
      private var _files:Dictionary = new Dictionary();
      
      private var _animations:Dictionary = new Dictionary();
      
      private var _textures:Dictionary = new Dictionary();
      
      private var _materials:Dictionary = new Dictionary();
      
      private var _surfaces:Dictionary = new Dictionary();
      
      private var _filters:Dictionary = new Dictionary();
      
      private var _modifiers:Dictionary = new Dictionary();
      
      private var _surfCloned:Dictionary = new Dictionary();
      
      private var _splines:Dictionary = new Dictionary();
      
      private var _autoSort:Boolean = false;
      
      private var _skinRoot:Pivot3D = new Pivot3D("Skin Root");
      
      private var _zipFile:FZip;
      
      private var _sceneContext:Scene3D;
      
      public function ZF3DLoader(request:*, parent:Pivot3D = null, sceneContext:Scene3D = null)
      {
         this._sceneContext = sceneContext;
         this._request = request;
         if(request is String)
         {
            request = request.replace(new RegExp("\\\\","g"),"/");
            name = request.substr(request.lastIndexOf("/") + 1);
            if(request.lastIndexOf("/") != -1)
            {
               this.resourcesPath = request.substr(0,request.lastIndexOf("/") + 1);
            }
         }
         else
         {
            name = getQualifiedClassName(request);
         }
         this._parent = parent || this;
         this._library = new Library3D(10);
         this._library.addEventListener("progress",this.progressResourcesEvent,false,0,true);
         this._library.addEventListener("complete",this.completeResourcesEvent,false,0,true);
         super(name || request);
      }
      
      private static function split(surf:Surface3D) : Vector.<Surface3D>
      {
         var c:Surface3D = null;
         var sVtx:Vector.<Number> = null;
         var sIdx:Vector.<uint> = null;
         var out:Vector.<Surface3D> = null;
         var e:int = 0;
         var v0:int = 0;
         var v1:int = 0;
         var v2:int = 0;
         var length:int = 0;
         var index:* = 0;
         var cLen:* = 0;
         var cCnt:* = 0;
         var cVtx:Vector.<Number> = null;
         var cIdx:Vector.<uint> = null;
         var maxIndex:int = 524287;
         var maxVertex:int = 65536;
         if(surf.vertexBytes.length / 4 / surf.sizePerVertex >= maxVertex)
         {
            sVtx = surf.vertexVector;
            sIdx = surf.indexVector;
            out = new Vector.<Surface3D>();
            length = int(sIdx.length);
            index = 0;
            c = new Surface3D(surf.name + "_split");
            c.format = surf.format;
            c.offset = surf.offset.concat();
            c.sizePerVertex = surf.sizePerVertex;
            c.material = surf.material;
            cLen = 0;
            cCnt = 0;
            cVtx = c.vertexVector;
            cIdx = c.indexVector;
            while(index < length)
            {
               if(c.vertexVector.length / surf.sizePerVertex >= maxVertex - surf.sizePerVertex)
               {
                  out.push(c);
                  c = new Surface3D(surf.name + "_split");
                  c.format = surf.format;
                  c.offset = surf.offset.concat();
                  c.sizePerVertex = surf.sizePerVertex;
                  c.material = surf.material;
                  cLen = 0;
                  cCnt = 0;
                  cVtx = c.vertexVector;
                  cIdx = c.indexVector;
               }
               v0 = sIdx[index++] * surf.sizePerVertex;
               v1 = sIdx[index++] * surf.sizePerVertex;
               v2 = sIdx[index++] * surf.sizePerVertex;
               e = 0;
               while(e < surf.sizePerVertex)
               {
                  var _loc18_:Number;
                  cVtx[_loc18_ = cLen++] = sVtx[e + v0];
                  e++;
               }
               e = 0;
               while(e < surf.sizePerVertex)
               {
                  cVtx[_loc18_ = cLen++] = sVtx[e + v1];
                  e++;
               }
               e = 0;
               while(e < surf.sizePerVertex)
               {
                  cVtx[_loc18_ = cLen++] = sVtx[e + v2];
                  e++;
               }
               cIdx[cCnt] = cCnt++;
               cIdx[cCnt] = cCnt++;
               cIdx[cCnt] = cCnt++;
            }
            surf.dispose();
            out.push(c);
            for each(c in out)
            {
               c.numTriangles = c.vertexVector.length / c.sizePerVertex / 3;
            }
            return out;
         }
         return Vector.<Surface3D>([surf]);
      }
      
      public function get bytesTotal() : uint
      {
         return this._bytesTotal;
      }
      
      public function get bytesLoaded() : uint
      {
         return this._bytesLoaded;
      }
      
      public function get loaded() : Boolean
      {
         return this._loaded;
      }
      
      public function get request() : *
      {
         return this._request;
      }
      
      public function load() : void
      {
         if(this._stream)
         {
            return;
         }
         if(this._request is ByteArray)
         {
            this.loadBytes(this._request as ByteArray);
         }
         else if(this._request is Class)
         {
            this.loadBytes(new (this._request as Class)() as ByteArray);
         }
         else if(this._request is URLStream)
         {
            this._stream = this._request as URLStream;
            this._stream.addEventListener("progress",this.progressEvent,false,0,true);
            this._stream.addEventListener("complete",this.completeEvent,false,0,true);
         }
         else
         {
            this._stream = new URLStream();
            this._stream.addEventListener("progress",this.progressEvent,false,0,true);
            this._stream.addEventListener("complete",this.completeEvent,false,0,true);
            this._stream.load(new URLRequest(this._request));
         }
      }
      
      private function progressEvent(e:ProgressEvent) : void
      {
         this._bytesLoaded = e.bytesLoaded;
         this._bytesTotal = e.bytesTotal;
         dispatchEvent(e);
      }
      
      private function completeEvent(e:Event) : void
      {
         var output:ByteArray = new ByteArray();
         this._stream.readBytes(output);
         this.loadBytes(output);
      }
      
      private function getFile(name:String) : ByteArray
      {
         var file:FZipFile = this._zipFile.getFileByName(name);
         if(!file)
         {
            throw new Error("Missing file \'" + name + "\' in " + this.name);
         }
         return file.content;
      }
      
      public function loadBytes(byteArray:ByteArray) : void
      {
         var files:XMLList;
         var animations:XMLList;
         var surfaces:XMLList;
         var maps:XMLList;
         var x:XML = null;
         var hasTexturesToLoad:Boolean = false;
         var path:String = null;
         var ready:Boolean = false;
         var resources:ILibraryExternalItem = null;
         var item:ByteArrayLoader = null;
         var texture:Texture3D = null;
         var formatMode:int = 0;
         var typeMode:int = 0;
         var source:String = null;
         var anim:ByteArrayLoader = null;
         var file:ByteArrayLoader = null;
         this._zipFile = new FZip();
         this._zipFile.loadBytes(byteArray);
         this._xml = XML(String(this.getFile("main.xml")));
         this._xml = XML(String(this.getFile("main.xml")));
         files = this._xml.files.file;
         animations = this._xml.animations.animation;
         surfaces = this._xml.surfaces.surface;
         maps = this._xml.maps.map;
         for each(x in surfaces)
         {
            item = new ByteArrayLoader(this.getFile(x.@source + ".vertex"));
            this._library.addItem(x.@source + ".vertex",item);
         }
         for each(x in maps)
         {
            texture = this._library.getItem(String(x.@source)) as Texture3D;
            formatMode = Texture3D.FORMAT_RGBA;
            typeMode = Texture3D.TYPE_2D;
            switch(x.@type.toString())
            {
               case "2d":
               case "rgba":
                  typeMode = Texture3D.TYPE_2D;
                  break;
               case "cube":
               case "cubemap":
                  typeMode = Texture3D.TYPE_CUBE;
            }
            if(x.@source != undefined && x.@source != "")
            {
               if(!texture)
               {
                  source = x.@source;
                  if(x.@format != undefined)
                  {
                     formatMode = int(x.@format);
                  }
                  else if(source.substr(-3).toLowerCase() == "atf")
                  {
                     formatMode = Texture3D.FORMAT_COMPRESSED;
                  }
                  if(this._sceneContext)
                  {
                     texture = this._sceneContext.library.getItem(source) as Texture3D;
                  }
                  if(!texture)
                  {
                     texture = this._library.getItem(source) as Texture3D;
                  }
                  if(!texture || texture.format != formatMode || texture.typeMode != typeMode)
                  {
                     try
                     {
                        if(formatMode != Texture3D.FORMAT_COMPRESSED)
                        {
                           hasTexturesToLoad = true;
                        }
                        texture = new Texture3D(this.getFile(source),false,formatMode,typeMode);
                     }
                     catch(e:*)
                     {
                        texture = new Texture3D(Device3D.nullBitmapData);
                     }
                  }
                  if(this._sceneContext)
                  {
                     this._sceneContext.library.addItem(source,texture);
                  }
                  this._library.addItem(source,texture);
                  this._library.push(texture);
               }
               texture.name = x.@source;
               this._textures[String(x.@id)] = texture;
            }
            else
            {
               this._textures[String(x.@id)] = new Texture3D(Device3D.nullBitmapData,false,formatMode,typeMode);
            }
         }
         for each(x in animations)
         {
            anim = new ByteArrayLoader(this.getFile(x.@source + ".animation"));
            this._library.addItem(x.@source + ".animation",anim);
         }
         for each(x in files)
         {
            file = new ByteArrayLoader(this.getFile(x.@id + ".bin"));
            this._library.addItem(x.@id + ".bin",file);
         }
         ready = true;
         for each(resources in this._library.itemsToLoad)
         {
            if(!resources.loaded)
            {
               ready = false;
            }
         }
         if(!hasTexturesToLoad)
         {
            setTimeout(this.completeResourcesEvent,1);
         }
         this._bytesLoaded = byteArray.length;
         this._bytesTotal = byteArray.length;
         this._loaded = true;
         this._zipFile = null;
      }
      
      public function close() : void
      {
         if(this._stream)
         {
            this._stream.close();
            this._stream = null;
         }
      }
      
      private function progressResourcesEvent(e:Event) : void
      {
         dispatchEvent(e);
      }
      
      private function completeResourcesEvent(e:Event = null) : void
      {
         var item:XML = null;
         var children:Vector.<Pivot3D> = null;
         var s:Scene3D = null;
         var file:ByteArray = null;
         var spline:Spline3D = null;
         var stream:Array = null;
         var knot:Knot3D = null;
         var surf:Surface3D = null;
         var vertex:ByteArray = null;
         var inputs:Array = null;
         var formats:Array = null;
         var i:int = 0;
         var len:int = 0;
         var ivector:Vector.<uint> = null;
         var mainSurf:Surface3D = null;
         var format:String = null;
         var frames:Vector.<Frame3D> = null;
         var anim:ByteArray = null;
         var fogColor:Array = null;
         var piv:Pivot3D = null;
         if(!this._library)
         {
            return;
         }
         var files:XMLList = this._xml.files.file;
         var animations:XMLList = this._xml.animations.animation;
         var surfaces:XMLList = this._xml.surfaces.surface;
         var instances:XMLList = this._xml.surfaces.instanceOf;
         var maps:XMLList = this._xml.maps.map;
         var filters:XMLList = this._xml.filters.filter;
         var materials:XMLList = this._xml.materials.material;
         var nodes:XMLList = this._xml.nodes;
         var modifiers:XMLList = this._xml.modifiers.modifier;
         var splines:XMLList = this._xml.splines.spline;
         for each(item in files)
         {
            file = ByteArrayLoader(this._library.getItem(String(item.@source))).data;
            file.endian = Endian.LITTLE_ENDIAN;
            this._files[String(item.@id)] = file;
         }
         for each(item in filters)
         {
            this._filters[String(item.@id)] = this.readFilter(item);
         }
         for each(item in materials)
         {
            this._materials[String(item.@id)] = this.readMaterial(item,maps);
         }
         for each(item in splines)
         {
            spline = new Spline3D();
            stream = item.@stream.split(",");
            while(stream.length)
            {
               knot = new Knot3D();
               knot.setTo(stream.shift(),stream.shift(),stream.shift());
               knot.inVec.setTo(stream.shift(),stream.shift(),stream.shift());
               knot.outVec.setTo(stream.shift(),stream.shift(),stream.shift());
               spline.knots.push(knot);
            }
            spline.closed = item.@closed == "true";
            this._splines[String(item.@id)] = spline;
         }
         for each(item in surfaces)
         {
            surf = new Surface3D(item.@source);
            vertex = ByteArrayLoader(this._library.getItem(item.@source + ".vertex")).data;
            inputs = item.@inputs.split(",");
            formats = item.@formats.split(",");
            for(i = 0; i < inputs.length; i++)
            {
               surf.addVertexData(Surface3D[inputs[i]],formats[i].substr(-1));
            }
            vertex.endian = Endian.LITTLE_ENDIAN;
            surf.vertexBytes = vertex;
            surf.indexVector = new Vector.<uint>();
            if(item.@numTriangles != undefined)
            {
               surf.numTriangles = int(item.@numTriangles);
            }
            if(item.@name != undefined)
            {
               surf.name = item.@name;
            }
            len = vertex.length / 4 / surf.sizePerVertex;
            ivector = surf.indexVector;
            for(i = 0; i < len; i++)
            {
               ivector[i] = i;
            }
            this._surfaces[String(item.@id)] = split(surf);
         }
         for each(item in instances)
         {
            mainSurf = this._surfaces[String(item.@surface)][0];
            surf = mainSurf.clone();
            surf.firstIndex = item.@firstIndex;
            surf.numTriangles = item.@numTriangles;
            if(surf.numTriangles == -1)
            {
               surf.numTriangles = mainSurf.numTriangles;
            }
            this._surfaces[String(item.@id)] = Vector.<Surface3D>([surf]);
         }
         for each(item in animations)
         {
            format = item.@format;
            frames = new Vector.<Frame3D>();
            anim = ByteArrayLoader(this._library.getItem(item.@source + ".animation")).data;
            anim.endian = Endian.LITTLE_ENDIAN;
            this._animations[String(item.@id)] = frames;
            if(format == "float3x4")
            {
               anim.position = 0;
               while(anim.bytesAvailable)
               {
                  frames.push(new Frame3D(Vector.<Number>([anim.readFloat(),anim.readFloat(),anim.readFloat(),0,anim.readFloat(),anim.readFloat(),anim.readFloat(),0,anim.readFloat(),anim.readFloat(),anim.readFloat(),0,anim.readFloat(),anim.readFloat(),anim.readFloat(),1])));
               }
            }
         }
         children = new Vector.<Pivot3D>();
         for each(item in modifiers)
         {
            this.readModifier(item);
         }
         s = (scene || this._sceneContext || Device3D.scene) as Scene3D;
         if(Boolean(s) && s.allowImportSettings)
         {
            s.allowImportSettings = false;
            if(this._xml.scene != undefined)
            {
               if(this._xml.scene.@fps != undefined)
               {
                  s.frameRate = this._xml.scene.@fps;
               }
               if(this._xml.scene.@clearColor != undefined)
               {
                  s.clearColor = this.fromXMLVector(this._xml.scene.@clearColor);
               }
               if(this._xml.scene.@antialias != undefined)
               {
                  s.antialias = this._xml.scene.@antialias;
               }
            }
            if(this._xml.lights != undefined)
            {
               s.lights.techniqueName = this._xml.lights.@techniqueName;
               s.lights.ambientColor = this.fromXMLVector(this._xml.lights.@ambientColor);
               s.lights.maxDirectionalLights = Math.max(this._xml.lights.@dirLights,s.lights.maxDirectionalLights);
               s.lights.maxPointLights = Math.max(this._xml.lights.@pointLights,s.lights.maxPointLights);
               s.lights.defaultLight = this._xml.lights.@useDefault == "false" ? null : s.lights.defaultLight;
               if(this._xml.lights.@gamma != undefined)
               {
                  s.lights.setGamma(this._xml.lights.@gamma,this._xml.lights.@gamma,this._xml.lights.@gamma);
               }
               if(this._xml.lights.@fog != undefined)
               {
                  fogColor = String(this._xml.lights.@fogColor).split(",");
                  s.lights.setFogProperties(this._xml.lights.@fog == "true" ? true : false,this._xml.lights.@fogNear,this._xml.lights.@fogFar,fogColor[0],fogColor[1],fogColor[2],1);
               }
            }
            if(this._xml.camera != undefined)
            {
               s.camera = this.readNode(this._xml.camera[0],modifiers) as Camera3D;
            }
         }
         var playPivots:Array = [];
         for each(item in nodes.children())
         {
            piv = this.readNode(item,modifiers);
            this._parent.addChild(piv);
            playPivots.push(piv);
         }
         for each(item in modifiers)
         {
            if(item.@type == "skin")
            {
               this.readSkin(item);
            }
            else if(item.@type == "collider")
            {
               this.readCollider(item);
            }
         }
         for each(piv in playPivots)
         {
            piv.gotoAndPlay(0);
         }
         if(this._autoSort)
         {
            this._parent.forEach(this.setLayerMode,Mesh3D);
            (this._parent.scene || Device3D.scene).setLayerSortMode(1000);
         }
         this._library = null;
         dispatchEvent(new Event("complete"));
      }
      
      override public function dispose() : void
      {
         this._request = null;
         this._library = null;
         super.dispose();
      }
      
      private function setLayerMode(m:Mesh3D) : void
      {
         var s:Surface3D = null;
         for each(s in m.surfaces)
         {
            if(Boolean(s.material) && s.material.transparent)
            {
               m.setLayer(1000,false);
               return;
            }
         }
      }
      
      private function readModifier(item:XML) : void
      {
         var l:XML = null;
         var labelArray:Array = null;
         var labelList:XMLList = null;
         var userData:Object = null;
         var userDataList:XMLList = null;
         var type:String = item.@type;
         if(type == "labels")
         {
            labelArray = [];
            labelList = item.label;
            for each(l in labelList)
            {
               labelArray[l.@name] = new Label3D(l.@name,l.@from,l.@to);
            }
            this._modifiers[String(item.@id)] = labelArray;
         }
         else if(type == "userData")
         {
            userData = new Object();
            userDataList = item.data;
            for each(l in userDataList)
            {
               userData[l.@name] = l.@value;
            }
            this._modifiers[String(item.@id)] = userData;
         }
         else
         {
            this._modifiers[String(item.@id)] = item;
         }
      }
      
      private function readCollider(item:XML) : void
      {
         var collider:Collider = null;
         var distance:Number = NaN;
         var radius:Number = NaN;
         var size:Array = null;
         var mesh:Mesh3D = null;
         var target:Pivot3D = this._nodes[int(item.@target)];
         var shape:int = int(item.@shape);
         switch(shape)
         {
            case Collider.SHAPE_NULL:
               collider = new Collider();
               break;
            case Collider.SHAPE_RAY:
               distance = Number(item.@distance);
               collider = new RayCollider(new Vector3D(),distance);
               break;
            case Collider.SHAPE_SPHERE:
               radius = Number(item.@radius);
               collider = new SphereCollider(radius);
               break;
            case Collider.SHAPE_BOX:
               size = String(item.@size).split(",");
               collider = new BoxCollider(size[0],size[1],size[2]);
               break;
            case Collider.SHAPE_MESH:
               mesh = this._nodes[int(item.@mesh)];
               collider = new MeshCollider(mesh);
         }
         collider.enabled = item.@enabled == "true" ? true : false;
         collider.isRigidBody = item.@isRigidBody == "true" ? true : false;
         collider.isStatic = item.@isStatic == "true" ? true : false;
         collider.isTrigger = item.@isTrigger == "true" ? true : false;
         collider.setMass(item.@mass);
         collider.friction = item.@friction;
         collider.restitution = item.@restitution;
         collider.neverSleep = item.@neverSleep == "true" ? true : false;
         collider.sleeping = item.@sleeping == "true" ? true : false;
         if(collider.sleeping)
         {
            collider.sleep();
         }
         else
         {
            collider.awake();
         }
         collider.collectContacts = item.@collectContacts == "true" ? true : false;
         collider.groups = item.@groups;
         target.collider = collider;
      }
      
      private function readSkin(item:XML) : void
      {
         var mesh:Mesh3D = null;
         var i:int = 0;
         var frame:Matrix3D = null;
         var bone:Pivot3D = null;
         var matrix:Matrix3D = null;
         var surf:Surface3D = null;
         var source:Surface3D = null;
         var f:Frame3D = null;
         var inv:Matrix3D = this._parent.transform.clone();
         this._parent.transform.identity();
         this._parent.updateTransforms(true);
         var skin:SkinModifier = new SkinModifier();
         var bones:Array = item.@bones.split(",");
         var targets:Array = item.@target.split(",");
         var surfIndex:Array = item.@surfaces.split(",");
         var skinData:Vector.<int> = new Vector.<int>();
         skin.skinData = new Vector.<Vector.<int>>();
         skin.bones = new Vector.<Pivot3D>();
         if(item.@bindTransform == undefined)
         {
            mesh = this._nodes[targets[0]] as Mesh3D;
            skin.bindTransform.copyFrom(mesh.world);
            if(mesh.frames)
            {
               for each(frame in mesh.frames)
               {
                  frame.append(mesh.invWorld);
               }
            }
            mesh.world = new Matrix3D();
            mesh.updateTransforms(true);
         }
         else
         {
            this.readMatrix(item.@bindTransform.split(","),skin.bindTransform);
         }
         for each(i in bones)
         {
            bone = this._nodes[i];
            skinData.push(skin.bones.length);
            skin.addBone(bone);
            matrix = new Matrix3D();
            if(item.invBoneMatrix != undefined)
            {
               this.readMatrix(item.invBoneMatrix.transform[skin.bones.length - 1].@data.split(","),matrix);
            }
            else
            {
               matrix.copyFrom(skin.bindTransform);
               matrix.append(bone.invWorld);
            }
            skin.invBoneMatrix[skin.bones.length - 1] = matrix;
         }
         if(item.@root == undefined)
         {
            for each(bone in skin.bones)
            {
               while(bone.parent != null && bone.parent != this._parent && bone.parent != this._skinRoot)
               {
                  bone = bone.parent;
               }
               bone.parent = this._skinRoot;
            }
            skin.root = this._skinRoot;
         }
         else
         {
            skin.root = this._nodes[String(item.@root)];
         }
         skin.root.parent = null;
         skin.root.lock = true;
         skin.update();
         this._parent.transform.copyFrom(inv);
         this._parent.updateTransforms(true);
         var surfaces:Vector.<Surface3D> = new Vector.<Surface3D>();
         for(i = 0; i < surfIndex.length; i++)
         {
            surf = this._surfaces[surfIndex[i]][0];
            if(item.surfaces != undefined)
            {
               skin.skinData[i] = Vector.<int>(item.surfaces.surface[i].@data.split(","));
            }
            else
            {
               skin.skinData[i] = skinData.concat();
            }
            surfaces.push(surf);
         }
         for(var t:int = 0; t < targets.length; t++)
         {
            mesh = this._nodes[targets[t]] as Mesh3D;
            if(!skin.mesh)
            {
               skin.mesh = mesh;
            }
            for(i = 0; i < mesh.surfaces.length; i++)
            {
               source = surfaces[i];
               if(source != mesh.surfaces[i])
               {
                  mesh.surfaces[i].sources[Surface3D.SKIN_WEIGHTS] = source;
                  mesh.surfaces[i].sources[Surface3D.SKIN_INDICES] = source;
               }
               Shader3D(mesh.surfaces[i].material).transform = new SkinTransformFilter(item.@bonesPerVertex);
            }
            if(!mesh.frames)
            {
               mesh.frames = new Vector.<Frame3D>();
            }
            if(mesh.frames.length != skin.totalFrames)
            {
               f = new Frame3D(mesh.transform.rawData,Frame3D.TYPE_NULL);
               mesh.transform = f;
               for(i = 0; i < skin.totalFrames; i++)
               {
                  mesh.frames.push(f);
               }
            }
            mesh.modifier = skin;
         }
         if(item.surfaces == undefined && skin.bones.length > Device3D.maxBonesPerSurface)
         {
            SkinModifier.split(skin,mesh.surfaces);
         }
      }
      
      private function readMatrix(transform:Array, out:Matrix3D) : Matrix3D
      {
         if(!out)
         {
            out = new Matrix3D();
         }
         out.rawData = Vector.<Number>([transform[0],transform[1],transform[2],0,transform[3],transform[4],transform[5],0,transform[6],transform[7],transform[8],0,transform[9],transform[10],transform[11],1]);
         return out;
      }
      
      private function readPoint(value:String, out:Point = null) : Point
      {
         if(!out)
         {
            out = new Point();
         }
         var vector:Array = value.split(",");
         out.x = vector[0];
         out.y = vector[1];
         return out;
      }
      
      private function readVector3D(value:String, out:Vector3D = null) : Vector3D
      {
         if(!out)
         {
            out = new Vector3D();
         }
         var vector:Array = value.split(",");
         out.x = vector[0];
         out.y = vector[1];
         out.z = vector[2];
         return out;
      }
      
      private function fromXMLColor(value:String) : int
      {
         var color:Array = value.split(",");
         return int(color[0]) << 16 | int(color[1]) << 8 | int(color[2]);
      }
      
      private function fromXMLVector(value:String) : Vector3D
      {
         var out:Vector3D = new Vector3D();
         var color:Array = value.split(",");
         out.x = int(color[0]) / 256;
         out.y = int(color[1]) / 256;
         out.z = int(color[2]) / 256;
         if(color[3])
         {
            out.w = int(color[3]) / 256;
         }
         return out;
      }
      
      private function readTextureMap(map:XMLList, maps:XMLList) : Texture3D
      {
         var type:String = null;
         var filter:String = null;
         var texture:Texture3D = this._textures[String(map.@map)] as Texture3D;
         if(texture)
         {
            try
            {
               type = maps[map.@map].@type;
               filter = maps[map.@map].@filter;
               if(type == "rgba")
               {
                  texture.typeMode = Texture3D.TYPE_2D;
               }
               if(type == "cube")
               {
                  texture.typeMode = Texture3D.TYPE_CUBE;
               }
               if(filter == "nearest")
               {
                  texture.filterMode = Texture3D.FILTER_NEAREST;
               }
            }
            catch(e:*)
            {
            }
         }
         return texture;
      }
      
      private function readFilter(item:XML) : FLSLFilter
      {
         var filter:FLSLFilter = null;
         var f:* = undefined;
         var byteCode:ByteArray = null;
         var param:FLSLParam = null;
         var sampler:FLSLSampler = null;
         filter = new (getDefinitionByName(item.@["class"]) as Class)();
         try
         {
            if(item.@byteCode != undefined)
            {
               byteCode = this._files[String(item.@byteCode)];
               filter.byteCode = byteCode;
            }
            if(item.@name != undefined)
            {
               filter.name = item.@name;
            }
            filter.techniqueName = item.@techniqueName == "null" ? null : item.@techniqueName;
            filter.blendMode = item.@blendMode == "null" ? null : item.@blendMode;
            filter.enabled = item.@enabled == "false" ? false : true;
            for each(f in item.param)
            {
               param = filter.params[String(f.@name)];
               if(param)
               {
                  param.value = Vector.<Number>(String(f.@value).split(","));
               }
            }
            for each(f in item.sampler)
            {
               sampler = filter.params[String(f.@name)];
               sampler.value = this._textures[String(f.@map)];
               if(f.@mip != undefined)
               {
                  sampler.value.mipMode = f.@mip;
               }
               if(f.@filter != undefined)
               {
                  sampler.value.filterMode = f.@filter;
               }
               if(f.@wrap != undefined)
               {
                  sampler.value.wrapMode = f.@wrap;
               }
               if(f.@bias != undefined)
               {
                  sampler.value.bias = f.@bias;
               }
               if(f.@format != undefined)
               {
                  sampler.value.format = f.@format;
               }
            }
         }
         catch(err:*)
         {
            trace("error reading filter",filter);
         }
         return filter;
      }
      
      private function readMaterial(xml:XML, maps:XMLList) : Material3D
      {
         if(xml.flsl != undefined)
         {
            return this.readFLSLMaterial(xml,maps);
         }
         return this.readShader(xml,maps);
      }
      
      private function readFLSLMaterial(xml:XML, maps:XMLList) : FLSLMaterial
      {
         var f:* = undefined;
         var param:FLSLParam = null;
         var sampler:FLSLSampler = null;
         var flsl:XMLList = xml.flsl;
         var byteCode:ByteArray = this._files[String(flsl.@byteCode)];
         var mat:FLSLMaterial = new FLSLMaterial(xml.@name,byteCode);
         try
         {
            for each(f in flsl.param)
            {
               param = mat.params[String(f.@name)];
               if(param)
               {
                  param.value = Vector.<Number>(String(f.@value).split(","));
               }
            }
            for each(f in flsl.sampler)
            {
               sampler = mat.params[String(f.@name)];
               sampler.value = this._textures[String(f.@map)];
               if(f.@mip != undefined)
               {
                  sampler.value.mipMode = f.@mip;
               }
               if(f.@filter != undefined)
               {
                  sampler.value.filterMode = f.@filter;
               }
               if(f.@wrap != undefined)
               {
                  sampler.value.wrapMode = f.@wrap;
               }
               if(f.@bias != undefined)
               {
                  sampler.value.bias = f.@bias;
               }
               if(f.@format != undefined)
               {
                  sampler.value.format = f.@format;
               }
            }
         }
         catch(err:*)
         {
         }
         return mat;
      }
      
      private function readShader(xml:XML, maps:XMLList) : Shader3D
      {
         var map:int = 0;
         var channel:int = 0;
         var postFilters:Array = null;
         var textureMap:Texture3D = null;
         var planarFilter:PlanarMapFilter = null;
         var n:int = 0;
         var shaderFilters:Array = null;
         var transparent:Boolean = false;
         var filters:Array = [];
         if(xml.bump != undefined)
         {
            map = int(xml.bump.@map);
            channel = int(maps[map].@channel);
            if(xml.bump.@map != undefined)
            {
               filters.push(this.readMap(maps,map,new NormalMapFilter(this.readTextureMap(xml.bump,maps),channel)));
            }
         }
         if(xml.diffuse != undefined)
         {
            if(xml.diffuse.@map != undefined)
            {
               if(Number(xml.diffuse.@level) != 100)
               {
                  filters.push(new ColorFilter(this.fromXMLColor(xml.diffuse.@color)));
               }
               map = int(xml.diffuse.@map);
               channel = int(maps[map].@channel);
               filters.push(this.readMap(maps,map,new TextureMapFilter(this.readTextureMap(xml.diffuse,maps),channel,BlendMode.NORMAL,Number(xml.diffuse.@level) / 100)));
            }
            else if(xml.diffuse.@color != undefined)
            {
               filters.push(new ColorFilter(this.fromXMLColor(xml.diffuse.@color)));
            }
         }
         if(xml.selfIllumination != undefined)
         {
            if(xml.selfIllumination.@color != undefined)
            {
               filters.push(new SelfColorFilter(this.fromXMLColor(xml.selfIllumination.@color),0));
            }
            else if(xml.selfIllumination.@level != undefined)
            {
               filters.push(new SelfColorFilter(0,Number(xml.selfIllumination.@level) / 100));
            }
         }
         if(xml.specular != undefined)
         {
            if(xml.specular.@map != undefined)
            {
               map = int(xml.specular.@map);
               channel = int(maps[map].@channel);
               filters.push(this.readMap(maps,map,new SpecularMapFilter(this.readTextureMap(xml.specular,maps),Number(xml.specular.@glossiness),Number(xml.specular.@level) / 100,channel)));
            }
            else if(Number(xml.specular.@level) > 0)
            {
               filters.push(new SpecularFilter(Number(xml.specular.@glossiness),Number(xml.specular.@level) / 100));
            }
         }
         if(xml.opacity != undefined)
         {
            transparent = true;
         }
         if(xml.@opacity != undefined && Number(xml.@opacity) != 100)
         {
            filters.push(new ColorFilter(16777215,Number(xml.@opacity) / 100,BlendMode.ALPHA));
            transparent = true;
         }
         if(xml.lightmap != undefined)
         {
            map = int(xml.lightmap.@map);
            channel = int(maps[map].@channel);
            if(xml.lightmap.@map != undefined)
            {
               filters.push(new LightMapFilter(this.readTextureMap(xml.lightmap,maps)));
            }
         }
         if(xml.reflection != undefined)
         {
            textureMap = this.readTextureMap(xml.reflection,maps);
            if(textureMap.typeMode == Texture3D.TYPE_CUBE)
            {
               filters.push(new ReflectionMapFilter(this.readTextureMap(xml.reflection,maps),Number(xml.reflection.@level) / 100,BlendMode.ADD));
            }
            if(textureMap.typeMode == Texture3D.TYPE_2D)
            {
               planarFilter = new PlanarMapFilter(this.readTextureMap(xml.reflection,maps),BlendMode.ADD,PlanarMapFilter.SPHERICAL);
               planarFilter.params.alpha.value = Vector.<Number>([Number(xml.reflection.@level) / 100]);
               filters.push(planarFilter);
            }
         }
         var enableLights:Boolean = true;
         if(xml.shader != undefined)
         {
            enableLights = xml.shader.@enableLights == "true" ? true : false;
            if(xml.shader.@filters != "")
            {
               shaderFilters = String(xml.shader.@filters).split(",");
            }
            for each(n in shaderFilters)
            {
               filters.push(this._filters[n]);
            }
         }
         var shader:Shader3D = new Shader3D(xml.@name,filters,enableLights);
         shader.postLightFilters = postFilters;
         if(xml.@twoSided == "true")
         {
            shader.twoSided = true;
         }
         if(transparent)
         {
            shader.transparent = true;
         }
         if(xml.shader != undefined)
         {
            shader.sourceFactor = xml.shader.@sourceFactor;
            shader.destFactor = xml.shader.@destFactor;
            shader.cullFace = xml.shader.@cullFace;
            shader.depthCompare = xml.shader.@depthCompare;
            shader.depthWrite = xml.shader.@depthWrite == "true" ? true : false;
         }
         return shader;
      }
      
      private function readMap(maps:XMLList, map:int, filter:FLSLFilter) : FLSLFilter
      {
         var object:* = filter;
         if(Number(maps[map].uRepeat.@value) != 1 || Number(maps[map].vRepeat.@value) != 1)
         {
            filter.params.repeat.value = Vector.<Number>([maps[map].uRepeat.@value,maps[map].vRepeat.@value]);
         }
         if(Number(maps[map].uOffset.@value) != 0 || Number(maps[map].vOffset.@value) != 0)
         {
            filter.params.offset.value = Vector.<Number>([maps[map].uOffset.@value,maps[map].vOffset.@value]);
         }
         return filter;
      }
      
      private function readBounds(xml:XML) : Boundings3D
      {
         var center:Array = xml.@center.split(",");
         var min:Array = xml.@min.split(",");
         var max:Array = xml.@max.split(",");
         var bounds:Boundings3D = new Boundings3D();
         bounds.center.setTo(center[0],center[1],center[2]);
         bounds.min.setTo(min[0],min[1],min[2]);
         bounds.max.setTo(max[0],max[1],max[2]);
         bounds.length.copyFrom(bounds.max);
         bounds.length.decrementBy(bounds.min);
         bounds.radius = xml.@radius;
         return bounds;
      }
      
      private function readNode(xml:XML, modifiers:XMLList) : Pivot3D
      {
         var pivot:Pivot3D = null;
         var x:XML = null;
         var i:int = 0;
         var mesh:Mesh3D = null;
         var camera:Camera3D = null;
         var shape:Shape3D = null;
         var splines:Array = null;
         var sp:ShadowProjector3D = null;
         var spType:String = null;
         var light:Light3D = null;
         var lightType:String = null;
         var part:Particles3D = null;
         var surfIndex:Array = null;
         var matIndex:Array = null;
         var surfGroup:Vector.<Surface3D> = null;
         var surf:Surface3D = null;
         var tint:Array = null;
         var mod:Array = null;
         var modIndex:int = 0;
         var modType:String = null;
         var data:Object = null;
         var d:* = undefined;
         var childs:XMLList = xml.children();
         var name:String = xml.@name;
         var type:String = xml.@type;
         var transform:Array = xml.@transform.split(",");
         switch(type)
         {
            case "mesh":
               pivot = new Mesh3D(name);
               mesh = pivot as Mesh3D;
               if(xml.@surfaces != "")
               {
                  surfIndex = String(xml.@surfaces).split(",");
                  matIndex = String(xml.@materials).split(",");
                  for(i = 0; i < surfIndex.length; i++)
                  {
                     surfGroup = this._surfaces[surfIndex[i]];
                     for each(surf in surfGroup)
                     {
                        surf = this._surfCloned[surf] == undefined ? surf : surf.clone();
                        surf.material = this._materials[matIndex[i]];
                        mesh.surfaces.push(surf);
                        this._surfCloned[surf] = true;
                     }
                  }
               }
               mesh.bounds = this.readBounds(xml);
               break;
            case "helper":
               pivot = new Pivot3D(name);
               break;
            case "camera":
               pivot = new Camera3D(name);
               camera = pivot as Camera3D;
               camera.fieldOfView = xml.@fov;
               camera.near = xml.@nearclip;
               camera.far = xml.@farclip;
               if(xml.@active == "true")
               {
                  this.activeCamera = camera;
               }
               break;
            case "shape":
               pivot = new Shape3D(name);
               shape = pivot as Shape3D;
               shape.color = this.fromXMLColor(xml.@color);
               splines = xml.@splines.split(",");
               while(splines.length)
               {
                  shape.splines.push(this._splines[splines.shift()]);
               }
               break;
            case "shadowProjector":
               pivot = new ShadowProjector3D(name);
               sp = pivot as ShadowProjector3D;
               sp.quality = xml.@quality;
               sp.cascades = xml.@cascades;
               sp.near = xml.@near;
               sp.far = xml.@far;
               sp.splitStrength = xml.@splitStrength;
               sp.autoFade = xml.@autoFade == "true" ? true : false;
               sp.autoFadeStrength = xml.@autoFadeStrength;
               sp.filter = xml.@filter;
               sp.depth = xml.@depth;
               spType = xml["@class"];
               if(spType == "directional")
               {
                  sp.type = Light3D.DIRECTIONAL;
               }
               else if(spType == "point")
               {
                  sp.type = Light3D.POINT;
               }
               else if(spType == "ambient")
               {
                  sp.type = Light3D.DIRECTIONAL;
               }
               if(xml.@radius != undefined)
               {
                  sp.setParams(this.fromXMLColor(xml.@color),xml.@radius,xml.@attenuation,xml.@multiplier,xml.@infinite == "true" ? true : false);
               }
               else
               {
                  sp.setParams(this.fromXMLColor(xml.@color),xml.@farAttenEnd,1 - Number(xml.@farAttenStart) / Number(xml.@farAttenEnd),xml.@multiplier,xml.@useFarAtten == "true" ? false : true);
               }
               break;
            case "light":
               pivot = new Light3D(name);
               light = pivot as Light3D;
               lightType = xml["@class"];
               if(lightType == "directional")
               {
                  light.type = Light3D.DIRECTIONAL;
               }
               else if(lightType == "point")
               {
                  light.type = Light3D.POINT;
               }
               else if(lightType == "ambient")
               {
                  light.type = Light3D.DIRECTIONAL;
               }
               if(xml.@radius != undefined)
               {
                  light.setParams(this.fromXMLColor(xml.@color),xml.@radius,xml.@attenuation,xml.@multiplier,xml.@infinite == "true" ? true : false);
               }
               else
               {
                  light.setParams(this.fromXMLColor(xml.@color),xml.@farAttenEnd,1 - Number(xml.@farAttenStart) / Number(xml.@farAttenEnd),xml.@multiplier,xml.@useFarAtten == "true" ? false : true);
               }
               break;
            case "particles":
               pivot = new Particles3D(name);
               part = pivot as Particles3D;
               part.blendMode = xml.@blendMode;
               part.duration = xml.@duration;
               if(xml.@tint != undefined)
               {
                  tint = xml.@tint.split(",");
                  part.setTint(tint[0],tint[1],tint[2],tint[3]);
               }
               part.setColors(xml.@colors.split(","),xml.@colorRatios.split(","));
               part.setAlphas(xml.@alphas.split(","),xml.@alphaRatios.split(","));
               part.useRandomColors = xml.@useRandomColors == "true" ? true : false;
               part.sortMode = xml.@sortMode;
               part.numParticles = xml.@numParticles;
               part.delay = xml.@delay;
               part.loops = xml.@loops;
               part.shots = xml.@shots;
               part.energy = this.readVector3D(xml.@energy);
               part.area = this.readVector3D(xml.@area);
               part.hemisphere = xml.@hemisphere == "true" ? true : false;
               part.startSize = this.readPoint(xml.@startSize);
               part.endSize = this.readPoint(xml.@endSize);
               part.randomScale = xml.@randomScale;
               part.spin = xml.@spin;
               part.randomSpin = xml.@randomSpin;
               part.velocity = this.readVector3D(xml.@velocity);
               part.gravity = this.readVector3D(xml.@gravity);
               part.gravityPower = xml.@gravityPower;
               part.randomVelocity = xml.@randomVelocity;
               part.worldVelocities = xml.@worldVelocities == "true" ? true : false;
               part.worldPositions = xml.@worldPositions == "true" ? true : false;
               part.textureFrames = this.readPoint(xml.@textureFrames);
               part.randomFrame = xml.@randomFrame == "true" ? true : false;
               part.reverse = xml.@reverse == "true" ? true : false;
               if(xml.@texture != undefined)
               {
                  part.texture = this._textures[String(xml.@texture)];
               }
               if(xml.@blendTexture != undefined)
               {
                  part.blendTexture = this._textures[String(xml.@blendTexture)];
               }
               break;
            default:
               pivot = new Pivot3D(name);
         }
         pivot.transform = new Matrix3D(Vector.<Number>([transform[0],transform[1],transform[2],0,transform[3],transform[4],transform[5],0,transform[6],transform[7],transform[8],0,transform[9],transform[10],transform[11],1]));
         if(xml.@animation != undefined)
         {
            pivot.frames = this._animations[String(xml.@animation)];
         }
         if(xml.@modifiers != undefined)
         {
            mod = xml.@modifiers.split(",");
            while(mod.length)
            {
               modIndex = mod.shift();
               modType = modifiers.(@id == modIndex).@type;
               if(modType == "labels")
               {
                  pivot.labels = this._modifiers[modIndex];
               }
               if(modType == "userData")
               {
                  if(!pivot.userData)
                  {
                     pivot.userData = {};
                  }
                  data = this._modifiers[modIndex];
                  for(d in data)
                  {
                     pivot.userData[d] = data[d];
                  }
               }
            }
         }
         if(xml.@visible == "false")
         {
            pivot.visible = false;
         }
         pivot.setLayer(xml.@layer,false);
         if(xml.@castShadows != undefined)
         {
            pivot.castShadows = xml.@castShadows == "true" ? true : false;
         }
         if(xml.@receiveShadows != undefined)
         {
            pivot.receiveShadows = xml.@receiveShadows == "true" ? true : false;
         }
         if(xml.collider != undefined)
         {
            trace(xml.collider.toXMLString());
         }
         this._nodes[String(xml.@id)] = pivot;
         for each(x in childs)
         {
            pivot.addChild(this.readNode(x,modifiers));
         }
         return pivot;
      }
   }
}

