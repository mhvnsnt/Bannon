package flare.physics.geom
{
   import flash.geom.*;
   
   public class BVH
   {
      
      private static const _min:Vector3D = new Vector3D();
      
      private static const _max:Vector3D = new Vector3D();
      
      private static const _average:Vector3D = new Vector3D();
      
      public static var maxDepth:int = 8;
      
      public var minX:Number;
      
      public var minY:Number;
      
      public var minZ:Number;
      
      public var maxX:Number;
      
      public var maxY:Number;
      
      public var maxZ:Number;
      
      public var parent:BVH;
      
      public var tris:Vector.<Triangle>;
      
      public var node0:BVH;
      
      public var node1:BVH;
      
      private var depth:Number;
      
      public function BVH(parent:BVH = null)
      {
         super();
         this.parent = parent;
         if(parent)
         {
            this.minX = parent.minX;
            this.minY = parent.minY;
            this.minZ = parent.minZ;
            this.maxX = parent.maxX;
            this.maxY = parent.maxY;
            this.maxZ = parent.maxZ;
         }
      }
      
      public function trim() : void
      {
         if(this.tris)
         {
            this.balance();
         }
         else
         {
            if(this.node0)
            {
               this.node0.trim();
            }
            if(this.node1)
            {
               this.node1.trim();
            }
         }
      }
      
      private function balance() : void
      {
         var t:Triangle = null;
         var v0:Vertex = null;
         var v1:Vertex = null;
         var v2:Vertex = null;
         _min.setTo(1000000,1000000,1000000);
         _max.setTo(-1000000,-1000000,-1000000);
         _average.setTo(0,0,0);
         var length:int = int(this.tris.length);
         for(var i:int = 0; i < length; i++)
         {
            t = this.tris[i];
            v0 = t.v0;
            v1 = t.v1;
            v2 = t.v2;
            if(v0.x < _min.x)
            {
               _min.x = v0.x;
            }
            if(v0.y < _min.y)
            {
               _min.y = v0.y;
            }
            if(v0.z < _min.z)
            {
               _min.z = v0.z;
            }
            if(v1.x < _min.x)
            {
               _min.x = v1.x;
            }
            if(v1.y < _min.y)
            {
               _min.y = v1.y;
            }
            if(v1.z < _min.z)
            {
               _min.z = v1.z;
            }
            if(v2.x < _min.x)
            {
               _min.x = v2.x;
            }
            if(v2.y < _min.y)
            {
               _min.y = v2.y;
            }
            if(v2.z < _min.z)
            {
               _min.z = v2.z;
            }
            if(v0.x > _max.x)
            {
               _max.x = v0.x;
            }
            if(v0.y > _max.y)
            {
               _max.y = v0.y;
            }
            if(v0.z > _max.z)
            {
               _max.z = v0.z;
            }
            if(v1.x > _max.x)
            {
               _max.x = v1.x;
            }
            if(v1.y > _max.y)
            {
               _max.y = v1.y;
            }
            if(v1.z > _max.z)
            {
               _max.z = v1.z;
            }
            if(v2.x > _max.x)
            {
               _max.x = v2.x;
            }
            if(v2.y > _max.y)
            {
               _max.y = v2.y;
            }
            if(v2.z > _max.z)
            {
               _max.z = v2.z;
            }
            _average.x += v0.x + v1.x + v2.x;
            _average.y += v0.y + v1.y + v2.y;
            _average.z += v0.z + v1.z + v2.z;
         }
         this.minX = _min.x > this.minX ? _min.x : this.minX;
         this.minY = _min.y > this.minY ? _min.y : this.minY;
         this.minZ = _min.z > this.minZ ? _min.z : this.minZ;
         this.maxX = _max.x < this.maxX ? _max.x : this.maxX;
         this.maxY = _max.y < this.maxY ? _max.y : this.maxY;
         this.maxZ = _max.z < this.maxZ ? _max.z : this.maxZ;
         _average.scaleBy(1 / (length * 3));
      }
      
      public function build(depth:int = 0) : void
      {
         var i:int = 0;
         var t:Triangle = null;
         var axis:int = 0;
         var center:Number = NaN;
         var min:Number = NaN;
         var max:Number = NaN;
         var l0:uint = 0;
         var l1:uint = 0;
         var v0:Vertex = null;
         var v1:Vertex = null;
         var v2:Vertex = null;
         var length:int = int(this.tris.length);
         this.balance();
         var nx:Number = this.maxX - this.minX;
         var ny:Number = this.maxY - this.minY;
         var nz:Number = this.maxZ - this.minZ;
         nx = _average.x - this.minX;
         ny = _average.y - this.minY;
         nz = _average.z - this.minZ;
         var maxAxis:Number = nx > ny ? (nx > nz ? nx : nz) : (ny > nz ? ny : nz);
         if(maxAxis == nx)
         {
            center = _average.x;
            axis = 0;
         }
         if(maxAxis == ny)
         {
            center = _average.y;
            axis = 1;
         }
         else if(maxAxis == nz)
         {
            center = _average.z;
            axis = 2;
         }
         this.node0 = new BVH(this);
         this.node1 = new BVH(this);
         this.node0.tris = new Vector.<Triangle>();
         this.node1.tris = new Vector.<Triangle>();
         for(i = 0; i < length; i++)
         {
            t = this.tris[i];
            v0 = t.v0;
            v1 = t.v1;
            v2 = t.v2;
            if(axis == 0)
            {
               min = v0.x < v1.x ? (v0.x < v2.x ? v0.x : v2.x) : (v1.x < v2.x ? v1.x : v2.x);
               max = v0.x > v1.x ? (v0.x > v2.x ? v0.x : v2.x) : (v1.x > v2.x ? v1.x : v2.x);
            }
            else if(axis == 1)
            {
               min = v0.y < v1.y ? (v0.y < v2.y ? v0.y : v2.y) : (v1.y < v2.y ? v1.y : v2.y);
               max = v0.y > v1.y ? (v0.y > v2.y ? v0.y : v2.y) : (v1.y > v2.y ? v1.y : v2.y);
            }
            else
            {
               min = v0.z < v1.z ? (v0.z < v2.z ? v0.z : v2.z) : (v1.z < v2.z ? v1.z : v2.z);
               max = v0.z > v1.z ? (v0.z > v2.z ? v0.z : v2.z) : (v1.z > v2.z ? v1.z : v2.z);
            }
            if(max < center)
            {
               var _loc18_:uint;
               this.node0.tris[_loc18_ = l0++] = t;
            }
            else if(min > center)
            {
               this.node1.tris[_loc18_ = l1++] = t;
            }
            else
            {
               this.node0.tris[_loc18_ = l0++] = t;
               var _loc19_:uint;
               this.node1.tris[_loc19_ = l1++] = t;
            }
         }
         if(axis == 0)
         {
            this.node0.maxX = center;
            this.node1.minX = center;
         }
         else if(axis == 1)
         {
            this.node0.maxY = center;
            this.node1.minY = center;
         }
         else
         {
            this.node0.maxZ = center;
            this.node1.minZ = center;
         }
         if(l0 == 0)
         {
            this.node0 = null;
         }
         if(l1 == 0)
         {
            this.node1 = null;
         }
         if(l0 == length && l1 == length)
         {
            this.node0 = null;
            this.node1 = null;
         }
         if(depth < maxDepth)
         {
            if(Boolean(this.node0) && Boolean(l0 > 10) && l0 != length)
            {
               this.node0.build(depth + 1);
            }
            if(Boolean(this.node1) && Boolean(l1 > 10) && l1 != length)
            {
               this.node1.build(depth + 1);
            }
         }
         if(Boolean(this.node0) || Boolean(this.node1))
         {
            this.tris = null;
         }
      }
      
      private function sort(out:Vector.<BVH>, count:int) : void
      {
         var i:int = 0;
         var j:* = 0;
         var e:* = 0;
         var min:Number = NaN;
         var bvh:BVH = null;
         for(i = 1; i < count; i++)
         {
            bvh = out[i];
            j = int(i - 1);
            e = i;
            min = bvh.depth;
            while(j >= 0 && out[j].depth > min)
            {
               var _loc8_:Number;
               out[_loc8_ = e--] = out[j--];
            }
            out[e] = bvh;
         }
      }
      
      public function intersectRay(from:Vector3D, direction:Vector3D, out:Vector.<BVH>, count:int = 0, sort:Boolean = true) : int
      {
         var tmin:Number = NaN;
         var tmax:Number = NaN;
         var tymin:Number = NaN;
         var tymax:Number = NaN;
         var tzmin:Number = NaN;
         var tzmax:Number = NaN;
         if(count >= 1024)
         {
            return count;
         }
         var t0:Number = 0;
         var t1:Number = Number.MAX_VALUE;
         if(direction.x >= 0)
         {
            tmin = (this.minX - from.x) / direction.x;
            tmax = (this.maxX - from.x) / direction.x;
         }
         else
         {
            tmin = (this.maxX - from.x) / direction.x;
            tmax = (this.minX - from.x) / direction.x;
         }
         if(direction.y >= 0)
         {
            tymin = (this.minY - from.y) / direction.y;
            tymax = (this.maxY - from.y) / direction.y;
         }
         else
         {
            tymin = (this.maxY - from.y) / direction.y;
            tymax = (this.minY - from.y) / direction.y;
         }
         if(tmin > tymax || tymin > tmax)
         {
            return count;
         }
         if(tymin > tmin)
         {
            tmin = tymin;
         }
         if(tymax < tmax)
         {
            tmax = tymax;
         }
         if(direction.z >= 0)
         {
            tzmin = (this.minZ - from.z) / direction.z;
            tzmax = (this.maxZ - from.z) / direction.z;
         }
         else
         {
            tzmin = (this.maxZ - from.z) / direction.z;
            tzmax = (this.minZ - from.z) / direction.z;
         }
         if(tmin > tzmax || tzmin > tmax)
         {
            return count;
         }
         if(tzmin > tmin)
         {
            tmin = tzmin;
         }
         if(tzmax < tmax)
         {
            tmax = tzmax;
         }
         if(tmin < t1 && tmax > t0)
         {
            if(this.tris)
            {
               this.depth = tmin;
               var _loc14_:Number;
               out[_loc14_ = count++] = this;
            }
            else
            {
               if(this.node0)
               {
                  count = this.node0.intersectRay(from,direction,out,count,sort);
               }
               if(this.node1)
               {
                  count = this.node1.intersectRay(from,direction,out,count,sort);
               }
            }
         }
         if(sort)
         {
            this.sort(out,count);
            sort = false;
         }
         return count;
      }
      
      public function intersectSphere(from:Vector3D, radius:Number, out:Vector.<BVH>, count:int = 0) : int
      {
         if(count >= 1024)
         {
            return count;
         }
         if(from.x + radius < this.minX)
         {
            return count;
         }
         if(from.x - radius > this.maxX)
         {
            return count;
         }
         if(from.y + radius < this.minY)
         {
            return count;
         }
         if(from.y - radius > this.maxY)
         {
            return count;
         }
         if(from.z + radius < this.minZ)
         {
            return count;
         }
         if(from.z - radius > this.maxZ)
         {
            return count;
         }
         if(this.tris)
         {
            var _loc5_:Number;
            out[_loc5_ = count++] = this;
         }
         else
         {
            if(this.node0)
            {
               count = this.node0.intersectSphere(from,radius,out,count);
            }
            if(this.node1)
            {
               count = this.node1.intersectSphere(from,radius,out,count);
            }
         }
         return count;
      }
   }
}

