package flare.loaders
{
   import flare.basic.*;
   import flare.core.*;
   import flare.flsl.*;
   import flare.materials.*;
   import flare.materials.filters.*;
   import flare.modifiers.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.events.*;
   import flash.geom.*;
   import flash.net.*;
   import flash.utils.*;
   
   public class Flare3DLoader2 extends Pivot3D implements ILibraryExternalItem
   {
      
      private var compressionLevel:int = 1;
      
      private var floatPrecision:int = 0;
      
      private var asyncCount:int = -1;
      
      private var asyncInterval:int = 1;
      
      public var activeCamera:Camera3D;
      
      internal var version:int;
      
      internal var magic:String;
      
      internal var resourcesPath:String = "";
      
      private var _request:*;
      
      private var _parent:Pivot3D;
      
      private var _sceneContext:Scene3D;
      
      private var _stream:URLStream;
      
      private var _bytes:ByteArray;
      
      private var _loaded:Boolean = false;
      
      private var _bytesLoaded:uint;
      
      private var _bytesTotal:uint;
      
      private var _resourcesTotal:uint;
      
      private var _library:Library3D = new Library3D();
      
      private var _header:Boolean;
      
      private var _nullMaterial:Shader3D = new Shader3D();
      
      private var _ids:Array = [];
      
      public function Flare3DLoader2(request:*, parent:Pivot3D = null, sceneContext:Scene3D = null)
      {
         this._parent = parent || this;
         this._request = request;
         this._sceneContext = sceneContext;
         this._library.addEventListener("progress",this.progressResourcesEvent,false,0,true);
         this._library.addEventListener("complete",this.completeResourcesEvent,false,0,true);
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
         super(name || request);
      }
      
      private static function readMatrix3D(input:ByteArray, compression:int = 0) : Frame3D
      {
         var i:int = 0;
         var vector:Vector.<Number> = Vector.<Number>([1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1]);
         if(compression == 0)
         {
            for(i = 0; i < 16; )
            {
               vector[i] = input.readFloat();
               if(i % 4 == 2)
               {
                  i += 2;
               }
               else
               {
                  i++;
               }
            }
         }
         else if(compression == 1)
         {
            for(i = 0; i < 12; )
            {
               vector[i] = input.readShort() / 500;
               if(i % 4 == 2)
               {
                  i += 2;
               }
               else
               {
                  i++;
               }
            }
            vector[12] = input.readFloat();
            vector[13] = input.readFloat();
            vector[14] = input.readFloat();
         }
         return new Frame3D(vector);
      }
      
      override public function dispose() : void
      {
         this._ids = null;
         this._nullMaterial.dispose();
         this._nullMaterial = null;
         this._library = null;
         this._bytes = null;
         this._stream = null;
         this._sceneContext = null;
         this._request = null;
         this._parent = null;
         this.activeCamera = null;
         super.dispose();
      }
      
      public function loadAsync(count:int = 10, interval:int = 1) : void
      {
         this.asyncCount = count;
         this.asyncInterval = interval;
         this.load();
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
            this.readHeader(this._stream);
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
         if(!this._header)
         {
            this.readHeader(this._stream);
         }
         this._bytesLoaded = e.bytesLoaded;
         dispatchEvent(e);
      }
      
      private function completeEvent(e:Event) : void
      {
         e.stopImmediatePropagation();
         var bytes:ByteArray = new ByteArray();
         this._stream.readBytes(bytes);
         this.loadBytes(bytes);
      }
      
      private function readHeader(bytes:IDataInput) : void
      {
         if(!this._header && bytes.bytesAvailable >= 13)
         {
            bytes.endian = Endian.LITTLE_ENDIAN;
            if(!this.magic)
            {
               this.magic = bytes.readMultiByte(3,"");
               this.version = bytes.readShort();
            }
            this._bytesTotal = bytes.readUnsignedInt();
            this._resourcesTotal = bytes.readUnsignedInt();
            this._bytesLoaded = bytes.bytesAvailable + 13;
            this._header = true;
         }
      }
      
      private function loadBytes(bytes:ByteArray) : void
      {
         var compressed:ByteArray = null;
         this._bytes = bytes;
         this._bytes.endian = Endian.LITTLE_ENDIAN;
         if(!this._header)
         {
            this.readHeader(bytes);
         }
         if(this.magic == "C3D")
         {
            compressed = new ByteArray();
            compressed.endian = Endian.LITTLE_ENDIAN;
            compressed.writeBytes(this._bytes,this._bytes.position);
            compressed.uncompress(CompressionAlgorithm.ZLIB);
            compressed.position = 0;
            this._bytes = compressed;
         }
         else if(this.magic != "F3D")
         {
            throw new Error("Invalid file format.");
         }
         this.nextChunk();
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
      
      public function close() : void
      {
         if(this._stream)
         {
            this._stream.close();
         }
      }
      
      private function nextChunk() : void
      {
         var chunk:ReadChunk = null;
         var count:* = this.asyncCount;
         while(Boolean(this._bytes.bytesAvailable) && (count == -1 || count-- > 0))
         {
            chunk = new ReadChunk(this._bytes);
            switch(chunk.name)
            {
               case "data":
                  this.readData(chunk);
                  break;
               case "obj":
                  this.readObject(chunk);
                  break;
               case "buffer":
                  this.readBuffer(chunk);
                  break;
               case "idx":
                  this.readIndices(chunk);
                  break;
               case "surf":
                  this.readSurface(chunk);
                  break;
               case "anim":
                  this.readAnimation(chunk);
                  break;
               case "shader":
                  this.readShader(chunk);
                  break;
               case "filter":
                  this.readFilter(chunk);
                  break;
               case "flsl":
                  this.readFLSLByteCode(chunk);
                  break;
               case "tex":
                  this.readTexture(chunk);
                  break;
               case "skin":
                  this.readSkin(chunk);
                  break;
               case "bounds":
                  this.readBounds(chunk);
                  break;
               default:
                  trace("chunk",chunk.name);
            }
            chunk.next();
         }
         if(this._bytes.bytesAvailable > 0)
         {
            if(this.asyncCount > 0)
            {
               setTimeout(this.nextChunk,this.asyncInterval);
            }
            else
            {
               this.nextChunk();
            }
         }
         else if(!this._library || this._library.items.length == 0)
         {
            this._parent.play();
            this._loaded = true;
            this._library = null;
            dispatchEvent(new Event("complete"));
         }
      }
      
      private function readData(chunk:ReadChunk) : void
      {
         this.compressionLevel = chunk.bytes.readUnsignedByte();
      }
      
      private function readTexture(chunk:ReadChunk) : void
      {
         var texture:Texture3D = null;
         var filter:int = 0;
         var wrap:int = 0;
         var mip:int = 0;
         var file:String = null;
         var length:uint = 0;
         var data:ByteArray = null;
         var NULL:int = 0;
         var EMBED:int = 1;
         var EXTERNAL:int = 2;
         var optimized:Boolean = chunk.bytes.readBoolean();
         var needsToLoad:Boolean = true;
         switch(chunk.bytes.readByte())
         {
            case NULL:
               texture = new Texture3D(Device3D.nullBitmapData,optimized);
               break;
            case EXTERNAL:
               file = this.resourcesPath + chunk.bytes.readUTF();
               texture = this._library.getItem(file) as Texture3D;
               if(!texture && Boolean(this._sceneContext))
               {
                  texture = this._sceneContext.library.getItem(file) as Texture3D;
               }
               if(!texture)
               {
                  texture = new Texture3D(file,optimized);
               }
               else
               {
                  needsToLoad = false;
               }
               break;
            case EMBED:
               length = chunk.bytes.readUnsignedInt();
               data = new ByteArray();
               data.writeBytes(chunk.bytes,chunk.bytes.position,length);
               texture = new Texture3D(data,optimized);
               chunk.bytes.position += length;
         }
         texture.name = chunk.bytes.readUTF();
         switch(chunk.bytes.readUTF())
         {
            case "nearest":
               texture.filterMode = Texture3D.FILTER_NEAREST;
               break;
            case "linear":
               texture.filterMode = Texture3D.FILTER_LINEAR;
               break;
            default:
               throw "Filter error.";
         }
         switch(chunk.bytes.readUTF())
         {
            case "repeat":
               texture.wrapMode = Texture3D.WRAP_REPEAT;
               break;
            case "clamp":
               texture.wrapMode = Texture3D.WRAP_CLAMP;
               break;
            default:
               throw "Wrap error.";
         }
         switch(chunk.bytes.readUTF())
         {
            case "mipnone":
               texture.mipMode = Texture3D.MIP_NONE;
               break;
            case "mipnearest":
               texture.mipMode = Texture3D.MIP_NEAREST;
               break;
            case "miplinear":
               texture.mipMode = Texture3D.MIP_LINEAR;
               break;
            default:
               throw "Mip error.";
         }
         if(needsToLoad)
         {
            this._library.addItem(name,texture);
            this._library.push(texture);
         }
         this._ids[chunk.id] = texture;
      }
      
      private function progressResourcesEvent(e:Event) : void
      {
      }
      
      private function completeResourcesEvent(e:Event) : void
      {
         this._parent.play();
         this._loaded = true;
         if(this.asyncCount == -1)
         {
            this._library = null;
         }
         dispatchEvent(e);
      }
      
      private function readFLSLByteCode(chunk:ReadChunk) : void
      {
         var flsl:ByteArray = new ByteArray();
         flsl.writeBytes(chunk.bytes,chunk.bytes.position,chunk.length);
         this._ids[chunk.id] = flsl;
      }
      
      private function readFilter(chunk:ReadChunk) : void
      {
         var filterBytes:int;
         var techniqueName:String;
         var channel:int;
         var filterClass:String = null;
         var filter:FLSLFilter = null;
         var data:ReadChunk = null;
         var paramName:String = null;
         var paramSize:int = 0;
         var paramFrames:int = 0;
         var i:int = 0;
         var textureName:String = null;
         filterClass = chunk.bytes.readUTF();
         switch(filterClass)
         {
            case "flare.materials.filters::TextureFilter":
               filterClass = "flare.materials.filters::TextureMapFilter";
               break;
            case "flare.materials.filters::EnvironmentFilter":
               filterClass = "flare.materials.filters::EnvironmentMapFilter";
               break;
            case "flare.materials.filters::PlanarFilter":
               throw "PlanarMapFilter is not supported yet.";
         }
         try
         {
            filter = new (getDefinitionByName(filterClass) as Class)();
         }
         catch(e:*)
         {
            throw new Error("The " + filterClass + " class was not found.\nPlease call to scene.registerClass( " + filterClass + " ).\nSee an example here: http://wiki.flare3d.com/index.php/Register_Class");
         }
         filterBytes = chunk.bytes.readShort();
         if(filterBytes > 0)
         {
            filter.byteCode = this._ids[filterBytes] as ByteArray;
         }
         filter.blendMode = chunk.bytes.readUTF();
         techniqueName = chunk.bytes.readUTF();
         channel = -1;
         switch(techniqueName)
         {
            case "World Space":
               techniqueName = "main";
               break;
            case "Object Space":
               techniqueName = "main";
               break;
            case "Per Pixel":
               techniqueName = "perPixel";
               break;
            case "Per Vertex":
               techniqueName = "perVertex";
               break;
            case "Channel 0":
               techniqueName = "main";
               channel = 0;
               break;
            case "Channel 1":
               techniqueName = "main";
               channel = 1;
               break;
            case "Color 0":
               techniqueName = "main";
               channel = 0;
               break;
            case "Color 1":
               techniqueName = "main";
               channel = 1;
               break;
            case "Color 2":
               techniqueName = "main";
               channel = 2;
               break;
            case "normal":
            case "main":
               break;
            default:
               trace("technique not found -",techniqueName);
               techniqueName = "main";
         }
         filter.techniqueName = techniqueName;
         while(chunk.bytesAvailable)
         {
            data = new ReadChunk(chunk.bytes);
            switch(data.name)
            {
               case "params":
                  while(data.bytesAvailable)
                  {
                     paramName = chunk.bytes.readUTF();
                     paramSize = int(chunk.bytes.readUnsignedByte());
                     switch(paramName)
                     {
                        case "power":
                           Object(filter).power = chunk.bytes.readFloat();
                           break;
                        case "level":
                           Object(filter).level = chunk.bytes.readFloat() / 5;
                           break;
                        case "mask":
                           Object(filter).threshold = chunk.bytes.readFloat();
                           break;
                        default:
                           for(i = 0; i < paramSize; i++)
                           {
                              if(filter.params[paramName])
                              {
                                 if(!filter.params[paramName].value)
                                 {
                                    filter.params[paramName].value = new Vector.<Number>();
                                 }
                                 filter.params[paramName].value[i] = chunk.bytes.readFloat();
                              }
                              else
                              {
                                 trace("param not found",paramName,paramSize);
                                 chunk.bytes.readFloat();
                              }
                           }
                     }
                     paramFrames = int(chunk.bytes.readUnsignedShort());
                     if(paramFrames > 0)
                     {
                     }
                  }
                  if(channel != -1)
                  {
                     Object(filter).channel = channel;
                  }
                  break;
               case "tex":
                  while(data.bytesAvailable)
                  {
                     textureName = chunk.bytes.readUTF();
                     if(filter.params[textureName])
                     {
                        filter.params[textureName].value = this._ids[chunk.bytes.readUnsignedShort()];
                     }
                     else
                     {
                        chunk.bytes.readUnsignedShort();
                     }
                  }
            }
            data.next();
         }
         this._ids[chunk.id] = filter;
      }
      
      private function readShader(chunk:ReadChunk) : void
      {
         var data:ReadChunk = null;
         var input:ByteArray = chunk.bytes;
         var name:String = input.readUTF();
         var enableLights:Boolean = input.readBoolean();
         var techniqueName:String = input.readUTF();
         var filters:Array = [];
         var shader:Shader3D = new Shader3D(name,null,enableLights,techniqueName == "normal" ? Shader3D.VERTEX_NORMAL : Shader3D.VERTEX_SKIN);
         shader.transparent = input.readBoolean();
         shader.twoSided = input.readBoolean();
         shader.depthWrite = input.readBoolean();
         shader.depthCompare = input.readUTF();
         shader.cullFace = input.readUTF();
         shader.sourceFactor = input.readUTF();
         shader.destFactor = input.readUTF();
         while(chunk.bytesAvailable)
         {
            data = new ReadChunk(input);
            if(data.name == "filters")
            {
               while(data.bytesAvailable)
               {
                  filters.push(this._ids[data.bytes.readUnsignedShort()]);
               }
            }
            data.next();
         }
         if(filters.length)
         {
            shader.filters = filters;
         }
         this._ids[chunk.id] = shader;
      }
      
      private function readBounds(chunk:ReadChunk) : void
      {
         var bounds:Boundings3D = new Boundings3D();
         bounds.center.x = chunk.bytes.readFloat();
         bounds.center.y = chunk.bytes.readFloat();
         bounds.center.z = chunk.bytes.readFloat();
         bounds.radius = chunk.bytes.readFloat();
         bounds.min.x = chunk.bytes.readFloat();
         bounds.min.y = chunk.bytes.readFloat();
         bounds.min.z = chunk.bytes.readFloat();
         bounds.max.x = chunk.bytes.readFloat();
         bounds.max.y = chunk.bytes.readFloat();
         bounds.max.z = chunk.bytes.readFloat();
         bounds.length.x = bounds.max.x - bounds.min.x;
         bounds.length.y = bounds.max.y - bounds.min.y;
         bounds.length.z = bounds.max.z - bounds.min.z;
         this._ids[chunk.id] = bounds;
      }
      
      private function readFrames(chunk:ReadChunk) : void
      {
      }
      
      private function readAnimation(chunk:ReadChunk) : void
      {
         var frame:Frame3D = null;
         var type:int = 0;
         var frames:Vector.<Frame3D> = new Vector.<Frame3D>();
         while(chunk.bytesAvailable)
         {
            type = int(chunk.bytes.readUnsignedByte());
            if(type != 255)
            {
               frame = readMatrix3D(chunk.bytes,this.compressionLevel);
               frame.type = type;
               frames.push(frame);
            }
            else
            {
               frames.push(frame);
            }
         }
         this._ids[chunk.id] = frames;
      }
      
      private function readSurface(chunk:ReadChunk) : void
      {
         var surf:Surface3D = new Surface3D(chunk.bytes.readUTF());
         surf.vertexVector = this._ids[chunk.bytes.readShort()];
         surf.indexVector = this._ids[chunk.bytes.readShort()];
         surf.numTriangles = chunk.bytes.readInt();
         surf.firstIndex = chunk.bytes.readInt();
         surf.sizePerVertex = chunk.bytes.readByte();
         chunk.bytes.readShort();
         for(var i:int = 0; i < surf.offset.length; i++)
         {
            surf.offset[i] = chunk.bytes.readByte();
            if(surf.offset[i] == -1)
            {
               continue;
            }
            switch(i)
            {
               case Surface3D.POSITION:
                  surf.format[i] = "float3";
                  break;
               case Surface3D.UV0:
                  surf.format[i] = "float2";
                  break;
               case Surface3D.UV1:
                  surf.format[i] = "float2";
                  break;
               case Surface3D.NORMAL:
               case Surface3D.TANGENT:
               case Surface3D.BITANGENT:
               case Surface3D.COLOR0:
               case Surface3D.COLOR1:
               case Surface3D.COLOR2:
                  surf.format[i] = "float3";
                  break;
               case Surface3D.SKIN_WEIGHTS:
                  surf.format[i] = "float2";
                  break;
               case Surface3D.SKIN_INDICES:
                  surf.format[i] = "float2";
            }
         }
         surf.material = this._ids[chunk.bytes.readShort()];
         surf.bounds = this._ids[chunk.bytes.readShort()];
         this._ids[chunk.id] = surf;
      }
      
      private function readIndices(chunk:ReadChunk) : void
      {
         var indices:Vector.<uint> = new Vector.<uint>();
         while(chunk.bytesAvailable)
         {
            indices.push(chunk.bytes.readUnsignedShort());
         }
         this._ids[chunk.id] = indices;
      }
      
      private function readBuffer(chunk:ReadChunk) : void
      {
         var i:* = 0;
         var vector:Vector.<Number> = new Vector.<Number>();
         while(chunk.bytesAvailable)
         {
            var _loc4_:Number;
            vector[_loc4_ = i++] = chunk.bytes.readFloat();
         }
         this._ids[chunk.id] = vector;
      }
      
      private function readObject(chunk:ReadChunk) : Pivot3D
      {
         var pivot:Pivot3D = null;
         var data:ReadChunk = null;
         var input:ByteArray = chunk.bytes;
         var type:String = input.readUTF();
         var name:String = input.readUTF();
         var matrix:Frame3D = readMatrix3D(chunk.bytes,this.compressionLevel);
         var layer:int = input.readShort();
         var parent:int = input.readShort();
         switch(type)
         {
            case "mesh":
               pivot = new Mesh3D(name);
               break;
            case "light":
               pivot = new Light3D(name);
               break;
            case "shape":
               pivot = new Shape3D(name);
               break;
            case "camera":
               pivot = new Camera3D(name);
               break;
            default:
               pivot = new Pivot3D(name);
         }
         while(chunk.bytesAvailable)
         {
            data = new ReadChunk(input);
            switch(data.name)
            {
               case "anim":
                  pivot.frames = this._ids[input.readShort()];
                  break;
               case "surf":
                  while(data.bytesAvailable)
                  {
                     Mesh3D(pivot).surfaces.push(this._ids[input.readShort()]);
                  }
                  break;
               case "skin":
                  Mesh3D(pivot).modifier = this._ids[input.readShort()];
                  SkinModifier(Mesh3D(pivot).modifier).mesh = pivot as Mesh3D;
                  break;
               case "light":
                  this.readLight(pivot as Light3D,data);
                  break;
               case "camera":
                  this.readCamera(pivot as Camera3D,data);
                  break;
               default:
                  trace(data.name);
            }
            data.next();
         }
         pivot.transform.copyFrom(matrix);
         pivot.parent = parent == -1 ? this._parent : this._ids[parent];
         pivot.setLayer(layer,false);
         if(type == "mesh")
         {
            Mesh3D(pivot).updateBoundings();
         }
         this._ids[chunk.id] = pivot;
         return pivot;
      }
      
      private function readLight(light:Light3D, chunk:ReadChunk) : void
      {
         light.type = chunk.bytes.readByte();
         light.setParams(chunk.bytes.readUnsignedInt(),chunk.bytes.readFloat(),chunk.bytes.readFloat(),chunk.bytes.readFloat(),chunk.bytes.readBoolean());
      }
      
      private function readCamera(camera:Camera3D, chunk:ReadChunk) : void
      {
         camera.fieldOfView = chunk.bytes.readFloat();
         camera.near = chunk.bytes.readFloat();
         camera.far = chunk.bytes.readFloat();
         if(!this.activeCamera)
         {
            this.activeCamera = camera;
         }
      }
      
      private function readSkin(chunk:ReadChunk) : void
      {
         var length:* = 0;
         var skinData:Vector.<int> = null;
         var skin:SkinModifier = new SkinModifier();
         skin.bones = new Vector.<Pivot3D>();
         skin.skinData = new Vector.<Vector.<int>>();
         skin.invBoneMatrix = new Vector.<Matrix3D>();
         var root:ReadChunk = new ReadChunk(chunk.bytes);
         skin.root = this._ids[root.bytes.readShort()];
         skin.root.name = "Skin Root";
         skin.root.parent = null;
         skin.root.lock = true;
         root.next();
         var bones:ReadChunk = new ReadChunk(chunk.bytes);
         while(bones.bytesAvailable)
         {
            skin.bones.push(this._ids[bones.bytes.readShort()]);
         }
         bones.next();
         var invMatrix:ReadChunk = new ReadChunk(chunk.bytes);
         while(invMatrix.bytesAvailable)
         {
            skin.invBoneMatrix.push(readMatrix3D(invMatrix.bytes,this.compressionLevel));
         }
         invMatrix.next();
         var data:ReadChunk = new ReadChunk(chunk.bytes);
         while(data.bytesAvailable)
         {
            length = data.bytes.readShort();
            for(skinData = new Vector.<int>(); length-- > 0; )
            {
               skinData.push(data.bytes.readShort());
            }
            skin.skinData.push(skinData);
         }
         data.next();
         skin.update();
         this._ids[chunk.id] = skin;
      }
   }
}

import flash.utils.ByteArray;

class ReadChunk
{
   
   public var name:String;
   
   public var id:int;
   
   public var length:uint;
   
   public var bytes:ByteArray;
   
   private var _pos:uint;
   
   public function ReadChunk(input:ByteArray)
   {
      super();
      this.name = input.readUTF();
      this.id = input.readShort();
      this.length = input.readUnsignedInt();
      this.bytes = input;
      this._pos = input.position;
   }
   
   public function get bytesAvailable() : int
   {
      return this._pos + this.length - this.bytes.position;
   }
   
   public function next() : void
   {
      this.bytes.position = this._pos + this.length;
   }
}
