package flare.core
{
   import flare.basic.*;
   import flare.flsl.*;
   import flare.materials.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.display3D.*;
   import flash.events.*;
   import flash.geom.*;
   import flash.utils.*;
   
   public class Surface3D extends EventDispatcher
   {
      
      public static const POSITION:int = 0;
      
      public static const UV0:int = 1;
      
      public static const UV1:int = 2;
      
      public static const NORMAL:int = 3;
      
      public static const TANGENT:int = 4;
      
      public static const BITANGENT:int = 5;
      
      public static const PARTICLE:int = 6;
      
      public static const SKIN_WEIGHTS:int = 7;
      
      public static const SKIN_INDICES:int = 8;
      
      public static const COLOR0:int = 9;
      
      public static const COLOR1:int = 10;
      
      public static const COLOR2:int = 11;
      
      public static const TARGET_POSITION:int = 12;
      
      public static const TARGET_NORMAL:int = 13;
      
      public static const UV2:int = 14;
      
      public static const UV3:int = 15;
      
      public var bounds:Boundings3D;
      
      public var vertexBuffer:VertexBuffer3D;
      
      public var vertexBytes:ByteArray;
      
      public var indexBuffer:IndexBuffer3D;
      
      public var indexBytes:ByteArray;
      
      public var numTriangles:int = -1;
      
      public var firstIndex:int = 0;
      
      public var sizePerVertex:int = 0;
      
      public var offset:Vector.<int> = new Vector.<int>(16,true);
      
      public var sources:Vector.<Surface3D> = new Vector.<Surface3D>(16,true);
      
      public var format:Vector.<String> = new Vector.<String>();
      
      public var name:String;
      
      public var scene:Scene3D;
      
      private var _material:Material3D;
      
      private var _indexVector:Vector.<uint>;
      
      private var _vertexVector:Vector.<Number>;
      
      private var _instanceOf:Surface3D;
      
      private var _polys:Vector.<Poly3D>;
      
      public var visible:Boolean = true;
      
      public function Surface3D(name:String = null)
      {
         super();
         this.name = name;
         for(var i:int = 0; i < this.offset.length; i++)
         {
            this.offset[i] = -1;
            this.format[i] = null;
         }
      }
      
      public function addVertexData(dataIndex:uint, size:int = -1, vector:Vector.<Number> = null) : int
      {
         var count:* = 0;
         var i:int = 0;
         var e:int = 0;
         var step:int = 0;
         var length:int = 0;
         var newVec:Vector.<Number> = null;
         if(this._instanceOf)
         {
            return this._instanceOf.addVertexData(dataIndex,size,vector);
         }
         if(size == -1)
         {
            switch(dataIndex)
            {
               case POSITION:
               case NORMAL:
               case COLOR0:
               case COLOR1:
               case COLOR2:
               case BITANGENT:
               case TANGENT:
                  size = 3;
                  break;
               case UV0:
               case UV1:
               case UV2:
               case UV3:
                  size = 2;
                  break;
               case PARTICLE:
                  size = 4;
                  break;
               case SKIN_INDICES:
               case SKIN_WEIGHTS:
                  size = Device3D.maxBonesPerVertex;
            }
         }
         this.format[dataIndex] = "float" + size;
         if(this.offset[dataIndex] != -1)
         {
            this.sizePerVertex = Math.max(this.sizePerVertex,this.offset[dataIndex] + size);
            return this.offset[dataIndex];
         }
         this.offset[dataIndex] = this.sizePerVertex;
         if(vector)
         {
            step = this.sizePerVertex + size;
            length = this.vertexVector.length / this.sizePerVertex;
            newVec = new Vector.<Number>(length * step);
            if(length == 0)
            {
               this.vertexVector = vector.concat();
            }
            else
            {
               for(i = 0; i < length; i++)
               {
                  for(e = 0; e < this.sizePerVertex; e++)
                  {
                     newVec[i * step + e] = this.vertexVector[i * this.sizePerVertex + e];
                  }
                  for(e = this.sizePerVertex; e < step; e++)
                  {
                     newVec[i * step + e] = vector[count++];
                  }
               }
               this.vertexVector = newVec;
            }
         }
         this.sizePerVertex += size;
         this.download();
         return this.offset[dataIndex];
      }
      
      public function removeVertexData(data:int) : Boolean
      {
         var c:int = 0;
         this.sources[data] = null;
         if(!this.hasVertexData(data))
         {
            return false;
         }
         if(this._instanceOf)
         {
            return this._instanceOf.removeVertexData(data);
         }
         var size:int = int(this.format[data].substr(-1));
         var offset:int = this.offset[data];
         var length:int = this.vertexVector.length / this.sizePerVertex;
         var newVec:Vector.<Number> = new Vector.<Number>(length * (this.sizePerVertex - size));
         var startAt:int = offset;
         var endAt:int = offset + size;
         var count:* = 0;
         for(var i:int = 0; i < length; i++)
         {
            for(c = 0; c < this.sizePerVertex; c++)
            {
               if(c < startAt || c >= endAt)
               {
                  var _loc11_:Number;
                  newVec[_loc11_ = count++] = this._vertexVector[i * this.sizePerVertex + c];
               }
            }
         }
         this.sizePerVertex -= size;
         for(i = data + 1; i < 16; i++)
         {
            if(this.offset[i] >= 0)
            {
               this.offset[i] -= size;
            }
         }
         this.offset[data] = -1;
         this.format[data] = null;
         this.vertexVector = newVec;
         this.download();
         return true;
      }
      
      public function hasVertexData(data:int) : Boolean
      {
         if(this._instanceOf)
         {
            return this._instanceOf.hasVertexData(data);
         }
         return this.offset[data] >= 0 || Boolean(this.sources[data]) ? true : false;
      }
      
      public function dispose() : void
      {
         for(var i:int = 0; i < this.sources.length; i++)
         {
            if(this.sources[i])
            {
               this.sources[i].dispose();
            }
         }
         this.download();
         this.scene = null;
         this.indexBytes = null;
         this.vertexBytes = null;
         this.bounds = null;
         this.offset = null;
         this.format = null;
         this._vertexVector = null;
         this._indexVector = null;
         if(this._material)
         {
            this._material.removeEventListener(Event.CHANGE,this.changedMaterialEvent);
            this._material = null;
         }
      }
      
      public function upload(scene:Scene3D) : void
      {
         if(this.instanceOf)
         {
            this.instanceOf.upload(scene);
            this.scene = scene;
            return;
         }
         if(this.scene)
         {
            return;
         }
         this.scene = scene;
         if(this.scene.surfaces.indexOf(this) == -1)
         {
            this.scene.surfaces.push(this);
         }
         if(this.scene.context)
         {
            this.contextEvent();
         }
         this.scene.addEventListener(Event.CONTEXT3D_CREATE,this.contextEvent);
         if(this._material)
         {
            this._material.upload(scene);
         }
      }
      
      public function download() : void
      {
         if(this.instanceOf)
         {
            this.instanceOf.download();
            return;
         }
         if(this.indexBuffer)
         {
            this.indexBuffer.dispose();
         }
         if(this.vertexBuffer)
         {
            this.vertexBuffer.dispose();
         }
         if(this.scene)
         {
            this.scene.removeEventListener(Event.CONTEXT3D_CREATE,this.contextEvent);
            this.scene.surfaces.splice(this.scene.surfaces.indexOf(this),1);
            this.scene = null;
         }
         this.indexBuffer = null;
         this.vertexBuffer = null;
         dispatchEvent(new Event("download"));
      }
      
      public function updateVertexBuffer(startVertex:int = 0, numVertices:int = -1) : void
      {
         if(!this.scene || !this.scene.context)
         {
            return;
         }
         if(Boolean(this._vertexVector) && this._vertexVector.length > 0)
         {
            if(numVertices == -1)
            {
               numVertices = this._vertexVector.length / this.sizePerVertex;
            }
            if(!this.vertexBuffer)
            {
               this.vertexBuffer = this.scene.context.createVertexBuffer(numVertices,this.sizePerVertex);
            }
            this.vertexBuffer.uploadFromVector(this._vertexVector,startVertex,numVertices);
         }
         else
         {
            if(!(Boolean(this.vertexBytes) && this.vertexBytes.length > 0))
            {
               throw new Error("Surface \'" + this.name + "\' does not have vertex data.");
            }
            if(numVertices == -1)
            {
               numVertices = this.vertexBytes.length / 4 / this.sizePerVertex;
            }
            if(!this.vertexBuffer)
            {
               this.vertexBuffer = this.scene.context.createVertexBuffer(numVertices,this.sizePerVertex);
            }
            this.vertexBuffer.uploadFromByteArray(this.vertexBytes,0,startVertex,numVertices);
         }
      }
      
      public function updateIndexBuffer(startIndex:int = 0, numIndices:int = -1) : void
      {
         var len:int = 0;
         var i:int = 0;
         if(!this.scene || !this.scene.context)
         {
            return;
         }
         if(Boolean(this._indexVector) && this._indexVector.length > 0)
         {
            if(this.numTriangles == -1)
            {
               this.numTriangles = this._indexVector.length / 3;
            }
            if(numIndices == -1)
            {
               numIndices = int(this._indexVector.length);
            }
            if(!this.indexBuffer)
            {
               this.indexBuffer = this.scene.context.createIndexBuffer(numIndices);
            }
            this.indexBuffer.uploadFromVector(this._indexVector,startIndex,numIndices);
         }
         else if(Boolean(this.indexBytes) && this.indexBytes.length > 0)
         {
            if(this.numTriangles == -1)
            {
               this.numTriangles = this.indexBytes.length / 2 / 3;
            }
            if(numIndices == -1)
            {
               numIndices = this.indexBytes.length / 2;
            }
            if(!this.indexBuffer)
            {
               this.indexBuffer = this.scene.context.createIndexBuffer(numIndices);
            }
            this.indexBuffer.uploadFromByteArray(this.indexBytes,0,startIndex,numIndices);
         }
         else
         {
            len = this._vertexVector ? int(this._vertexVector.length / this.sizePerVertex) : int(this.vertexBytes.length / 4 / this.sizePerVertex);
            this._indexVector = new Vector.<uint>(len);
            for(i = 0; i < len; i++)
            {
               this._indexVector[i] = i;
            }
            this.indexBuffer = this.scene.context.createIndexBuffer(this._indexVector.length);
            this.indexBuffer.uploadFromVector(this._indexVector,0,this._indexVector.length);
            this.numTriangles = len / 3;
         }
      }
      
      private function contextEvent(e:Event = null) : void
      {
         if(this.instanceOf)
         {
            return;
         }
         if(this.vertexBuffer)
         {
            this.vertexBuffer.dispose();
         }
         if(this.indexBuffer)
         {
            this.indexBuffer.dispose();
         }
         this.vertexBuffer = null;
         this.indexBuffer = null;
         this.updateVertexBuffer();
         this.updateIndexBuffer();
         dispatchEvent(new Event("upload"));
      }
      
      override public function toString() : String
      {
         return "[object Surface3D name:" + this.name + " triangles:" + this.numTriangles + "]";
      }
      
      public function clone() : Surface3D
      {
         var g:Surface3D = new Surface3D(this.name);
         g.instanceOf = this.instanceOf || this;
         g.numTriangles = this.numTriangles;
         g.firstIndex = this.firstIndex;
         g.material = this.material;
         return g;
      }
      
      public function updateBoundings() : Boundings3D
      {
         var dx:Number = NaN;
         var dy:Number = NaN;
         var dz:Number = NaN;
         var temp:Number = NaN;
         var x:Number = NaN;
         var y:Number = NaN;
         var z:Number = NaN;
         if(this._instanceOf)
         {
            this.bounds = this._instanceOf.updateBoundings();
            return this.bounds;
         }
         this.bounds = new Boundings3D();
         this.bounds.min.setTo(10000000,10000000,10000000);
         this.bounds.max.setTo(-10000000,-10000000,-10000000);
         var v:Vector.<Number> = this.vertexVector;
         var l:int = int(v.length);
         for(var i:int = this.offset[POSITION]; i < l; i += this.sizePerVertex)
         {
            x = v[i];
            y = v[i + 1];
            z = v[i + 2];
            if(x < this.bounds.min.x)
            {
               this.bounds.min.x = x;
            }
            if(y < this.bounds.min.y)
            {
               this.bounds.min.y = y;
            }
            if(z < this.bounds.min.z)
            {
               this.bounds.min.z = z;
            }
            if(x > this.bounds.max.x)
            {
               this.bounds.max.x = x;
            }
            if(y > this.bounds.max.y)
            {
               this.bounds.max.y = y;
            }
            if(z > this.bounds.max.z)
            {
               this.bounds.max.z = z;
            }
         }
         this.bounds.length.x = this.bounds.max.x - this.bounds.min.x;
         this.bounds.length.y = this.bounds.max.y - this.bounds.min.y;
         this.bounds.length.z = this.bounds.max.z - this.bounds.min.z;
         this.bounds.center.x = this.bounds.length.x * 0.5 + this.bounds.min.x;
         this.bounds.center.y = this.bounds.length.y * 0.5 + this.bounds.min.y;
         this.bounds.center.z = this.bounds.length.z * 0.5 + this.bounds.min.z;
         for(i = 0; i < l; i += this.sizePerVertex)
         {
            x = v[i];
            y = v[i + 1];
            z = v[i + 2];
            dx = this.bounds.center.x - x;
            dy = this.bounds.center.y - y;
            dz = this.bounds.center.z - z;
            temp = dx * dx + dy * dy + dz * dz;
            if(temp > this.bounds.radius)
            {
               this.bounds.radius = temp;
            }
         }
         this.bounds.radius = Math.sqrt(this.bounds.radius);
         dispatchEvent(new Event(Event.CHANGE));
         return this.bounds;
      }
      
      public function get material() : Material3D
      {
         return this._material;
      }
      
      public function set material(value:Material3D) : void
      {
         if(this._material)
         {
            this._material.removeEventListener(Event.CHANGE,this.changedMaterialEvent);
         }
         if(Boolean(value) && value.validate(this))
         {
            this._material = value;
            this._material.validate(this);
            this._material.addEventListener(Event.CHANGE,this.changedMaterialEvent,false,0,true);
         }
      }
      
      private function changedMaterialEvent(e:Event) : void
      {
         this._material.validate(this);
      }
      
      public function get vertexVector() : Vector.<Number>
      {
         var i:uint = 0;
         if(this._instanceOf)
         {
            return this._instanceOf.vertexVector;
         }
         if(!this._vertexVector)
         {
            this._vertexVector = new Vector.<Number>();
            if(this.vertexBytes)
            {
               this.vertexBytes.position = 0;
               i = 0;
               while(this.vertexBytes.bytesAvailable)
               {
                  this._vertexVector[i++] = this.vertexBytes.readFloat();
               }
            }
         }
         return this._vertexVector;
      }
      
      public function set vertexVector(value:Vector.<Number>) : void
      {
         if(this._instanceOf)
         {
            this._instanceOf._vertexVector = value;
         }
         else
         {
            this._vertexVector = value;
         }
      }
      
      public function get indexVector() : Vector.<uint>
      {
         if(this._instanceOf)
         {
            return this._instanceOf.indexVector;
         }
         if(!this._indexVector)
         {
            this._indexVector = new Vector.<uint>();
            if(this.indexBytes)
            {
               this.indexBytes.position = 0;
               while(this.indexBytes.bytesAvailable)
               {
                  this._indexVector.push(this.indexBytes.readUnsignedShort(),this.indexBytes.readUnsignedShort(),this.indexBytes.readUnsignedShort());
               }
            }
         }
         return this._indexVector;
      }
      
      public function set indexVector(value:Vector.<uint>) : void
      {
         if(this._instanceOf)
         {
            this._instanceOf.indexVector = value;
         }
         else
         {
            this._indexVector = value;
         }
      }
      
      public function get instanceOf() : Surface3D
      {
         return this._instanceOf;
      }
      
      public function set instanceOf(value:Surface3D) : void
      {
         this._instanceOf = value;
         if(value)
         {
            this._instanceOf.addEventListener("download",this.instanceStateEvent,false,0,true);
            this._instanceOf.addEventListener("upload",this.instanceStateEvent,false,0,true);
            this._instanceOf.addEventListener("dispose",this.instanceStateEvent,false,0,true);
            this.vertexBuffer = this._instanceOf.vertexBuffer;
            this.vertexBytes = this._instanceOf.vertexBytes;
            this.indexBuffer = this._instanceOf.indexBuffer;
            this.indexBytes = this._instanceOf.indexBytes;
            this.sizePerVertex = this._instanceOf.sizePerVertex;
            this.offset = this._instanceOf.offset;
            this.sources = this._instanceOf.sources;
            this.format = this._instanceOf.format;
            this.bounds = this._instanceOf.bounds;
         }
      }
      
      public function get polys() : Vector.<Poly3D>
      {
         if(this._instanceOf)
         {
            return this._instanceOf.polys;
         }
         return this._polys;
      }
      
      public function set polys(value:Vector.<Poly3D>) : void
      {
         if(this._instanceOf)
         {
            this._instanceOf.polys = value;
         }
         else
         {
            this._polys = value;
         }
      }
      
      private function instanceStateEvent(e:Event) : void
      {
         this.instanceOf = this._instanceOf;
      }
   }
}

