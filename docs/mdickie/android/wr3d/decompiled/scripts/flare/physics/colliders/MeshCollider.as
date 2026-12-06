package flare.physics.colliders
{
   import flare.core.*;
   import flare.materials.*;
   import flare.physics.geom.*;
   import flare.utils.*;
   import flash.geom.*;
   import flash.utils.*;
   
   public class MeshCollider extends Collider
   {
      
      private static const raw:Vector.<Number> = new Vector.<Number>(16,true);
      
      private var _tris:Vector.<Triangle>;
      
      private var _vertices:Vector.<Vertex>;
      
      private var _edges:Vector.<Edge>;
      
      private var _bvh:BVH;
      
      private var _mesh:Mesh3D;
      
      private var _edgeThreshold:Number = 0.9;
      
      private var _max:Vector3D = new Vector3D();
      
      private var _min:Vector3D = new Vector3D();
      
      private var _length:Vector3D = new Vector3D();
      
      private var _center:Vector3D = new Vector3D();
      
      private var _bounds:Boundings3D = new Boundings3D();
      
      private var _radius:Number;
      
      private var _tests:uint;
      
      public function MeshCollider(mesh:Mesh3D)
      {
         super();
         this.shape = SHAPE_MESH;
         this.setMesh(mesh);
         this.isStatic = true;
         this.setMass(1);
      }
      
      override public function update(timeStep:Number) : void
      {
         if(isRigidBody)
         {
            isStatic = true;
         }
         super.update(timeStep);
         Pivot3DUtils.getBounds(this._mesh,this._bounds,this._mesh.scene,false);
         minX = this._bounds.min.x;
         minY = this._bounds.min.y;
         minZ = this._bounds.min.z;
         maxX = this._bounds.max.x;
         maxY = this._bounds.max.y;
         maxZ = this._bounds.max.z;
      }
      
      private function setMesh(value:Mesh3D) : void
      {
         var s:Surface3D = null;
         this._mesh = value;
         if(!this._mesh)
         {
            return;
         }
         this.reset();
         var scale:Vector3D = this._mesh.getScale(false);
         var matrix:Matrix3D = new Matrix3D();
         matrix.appendScale(scale.x,scale.y,scale.z);
         for each(s in this._mesh.surfaces)
         {
            this.addSurface(s,matrix);
         }
         this.build();
         this.findEdges();
      }
      
      private function reset() : void
      {
         this._vertices = new Vector.<Vertex>();
         this._edges = new Vector.<Edge>();
         this._tris = new Vector.<Triangle>();
         this._bvh = new BVH();
         minX = minY = minZ = 1000000;
         maxX = maxY = maxZ = -1000000;
      }
      
      private function build() : void
      {
         this._bvh.tris = this._tris;
         this._bvh.minX = minX;
         this._bvh.minY = minY;
         this._bvh.minZ = minZ;
         this._bvh.maxX = maxX;
         this._bvh.maxY = maxY;
         this._bvh.maxZ = maxZ;
         this._bvh.build();
         this._bvh.trim();
         this._mesh.world.copyColumnTo(3,position);
         var mx:Number = Math.max(Math.abs(maxX - position.x),Math.abs(minX - position.x));
         var my:Number = Math.max(Math.abs(maxY - position.y),Math.abs(minY - position.y));
         var mz:Number = Math.max(Math.abs(maxZ - position.z),Math.abs(minZ - position.z));
         this._radius = Math.sqrt(mx * mx + my * my + mz * mz);
         this._max.x = maxX - position.x;
         this._max.y = maxY - position.y;
         this._max.z = maxZ - position.z;
         this._min.x = minX - position.x;
         this._min.y = minY - position.y;
         this._min.z = minZ - position.z;
      }
      
      private function addSurface(surface:Surface3D, transform:Matrix3D = null) : void
      {
         var maxX:Number = NaN;
         var maxY:Number = NaN;
         var maxZ:Number = NaN;
         var minX:Number = NaN;
         var minY:Number = NaN;
         var minZ:Number = NaN;
         var x:Number = NaN;
         var y:Number = NaN;
         var z:Number = NaN;
         var v:Vertex = null;
         var v0:Vertex = null;
         var v1:Vertex = null;
         var v2:Vertex = null;
         var start:* = 0;
         var end:int = int(surface.indexVector.length);
         var vertex:Vector.<Number> = surface.vertexVector;
         var indices:Vector.<uint> = surface.indexVector;
         var sizePerVertex:int = surface.sizePerVertex;
         var material:Material3D = surface.material;
         if(transform)
         {
            transform.copyRawDataTo(raw);
         }
         var tri:int = int(this._tris.length);
         var vert:* = int(this._vertices.length);
         var fromVertex:int = int(this._vertices.length);
         var length:int = int(vertex.length);
         minX = minY = minZ = 10000000;
         maxX = maxY = maxZ = -10000000;
         this._vertices.length += length / sizePerVertex;
         this._tris.length += indices.length / 3;
         for(var i:int = 0; i < length; i += sizePerVertex)
         {
            x = vertex[i];
            y = vertex[i + 1];
            z = vertex[i + 2];
            v = new Vertex();
            if(transform)
            {
               v.x = x * raw[0] + y * raw[4] + z * raw[8] + raw[12];
               v.y = x * raw[1] + y * raw[5] + z * raw[9] + raw[13];
               v.z = x * raw[2] + y * raw[6] + z * raw[10] + raw[14];
            }
            else
            {
               v.x = x;
               v.y = y;
               v.z = z;
            }
            var _loc27_:Number;
            this._vertices[_loc27_ = vert++] = v;
            if(v.x < minX)
            {
               minX = v.x;
            }
            if(v.y < minY)
            {
               minY = v.y;
            }
            if(v.z < minZ)
            {
               minZ = v.z;
            }
            if(v.x > maxX)
            {
               maxX = v.x;
            }
            if(v.y > maxY)
            {
               maxY = v.y;
            }
            if(v.z > maxZ)
            {
               maxZ = v.z;
            }
         }
         while(start < end)
         {
            v0 = this._vertices[fromVertex + indices[start++]];
            v1 = this._vertices[fromVertex + indices[start++]];
            v2 = this._vertices[fromVertex + indices[start++]];
            this._tris[tri] = new Triangle(v0,v1,v2);
            this._tris[tri].material = material;
            tri++;
         }
         if(minX < this.minX)
         {
            this.minX = minX;
         }
         if(minY < this.minY)
         {
            this.minY = minY;
         }
         if(minZ < this.minZ)
         {
            this.minZ = minZ;
         }
         if(maxX > this.maxX)
         {
            this.maxX = maxX;
         }
         if(maxY > this.maxY)
         {
            this.maxY = maxY;
         }
         if(maxZ > this.maxZ)
         {
            this.maxZ = maxZ;
         }
      }
      
      final private function isSharedEdge(e:Edge, list:Edge = null) : void
      {
         var rx:Number = NaN;
         var ry:Number = NaN;
         var rz:Number = NaN;
         var rw:Number = NaN;
         var n0:Vector3D = null;
         var n1:Vector3D = null;
         var dot:Number = NaN;
         if(!e.valid)
         {
            return;
         }
         var EPSILON:Number = 0.001;
         var v:Edge = e.next;
         var r:Boolean = true;
         var ex:Number = e.v0.x + e.v1.x;
         var ey:Number = e.v0.y + e.v1.y;
         var ez:Number = e.v0.z + e.v1.z;
         while(v)
         {
            rx = ex - (v.v0.x + v.v1.x);
            ry = ey - (v.v0.y + v.v1.y);
            rz = ez - (v.v0.z + v.v1.z);
            rw = rx + ry + rz;
            if(rw < 0)
            {
               rw = -rw;
            }
            if(rw < EPSILON)
            {
               n0 = e.tri.n;
               n1 = v.tri.n;
               dot = n0.x * n1.x + n0.y * n1.y + n0.z * n1.z;
               if(dot < 0)
               {
                  dot = -dot;
               }
               if(dot > this._edgeThreshold)
               {
                  e.valid = false;
                  v.valid = false;
                  r = false;
               }
            }
            v = v.next;
            ++this._tests;
         }
      }
      
      final private function findEdges() : void
      {
         var hash:int = 0;
         var h:Edge = null;
         var i:* = 0;
         var t:Triangle = null;
         var h0:int = 0;
         var h1:int = 0;
         var h2:int = 0;
         var table:Dictionary = new Dictionary();
         var len:int = int(this._tris.length);
         var size:Number = 1;
         for(i = int(len - 1); i >= 0; i--)
         {
            t = this._tris[i];
            h0 = (t.e0.v0.x + t.e0.v1.x) * size;
            h1 = (t.e1.v0.x + t.e1.v1.x) * size;
            h2 = (t.e2.v0.x + t.e2.v1.x) * size;
            h = table[h0];
            t.e0.next = h;
            table[h0] = t.e0;
            h = table[h1];
            t.e1.next = h;
            table[h1] = t.e1;
            h = table[h2];
            t.e2.next = h;
            table[h2] = t.e2;
         }
         for(i = 0; i < len; i++)
         {
            t = this._tris[i];
            this.isSharedEdge(t.e0);
            this.isSharedEdge(t.e1);
            this.isSharedEdge(t.e2);
         }
      }
      
      public function get tris() : Vector.<Triangle>
      {
         return this._tris;
      }
      
      public function get bvh() : BVH
      {
         return this._bvh;
      }
      
      public function get mesh() : Mesh3D
      {
         return this._mesh;
      }
      
      override public function clone() : Collider
      {
         var collider:MeshCollider = new MeshCollider(this.mesh);
         collider.isStatic = isStatic;
         collider.isTrigger = isTrigger;
         collider.isRigidBody = isRigidBody;
         collider.setMass(mass);
         collider.enabled = enabled;
         collider.groups = groups;
         collider.collectContacts = collectContacts;
         collider.gravity = gravity;
         collider.neverSleep = neverSleep;
         collider.sleepingFactor = sleepingFactor;
         return collider;
      }
   }
}

