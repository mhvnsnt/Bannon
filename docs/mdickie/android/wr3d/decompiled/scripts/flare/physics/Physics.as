package flare.physics
{
   import flare.core.*;
   import flare.materials.*;
   import flare.materials.filters.*;
   import flare.physics.colliders.*;
   import flare.physics.test.*;
   import flare.primitives.*;
   import flash.geom.*;
   
   public class Physics
   {
      
      private static const ray:RayCollider = new RayCollider();
      
      private static const raw:Vector.<Number> = new Vector.<Number>(16,true);
      
      private static const s:Vector3D = new Vector3D();
      
      public static const MAX_COLLIDERS:uint = 65536;
      
      public static const MAX_CONTACTS:uint = 65536;
      
      public static var allowOverlaping:Number = 0.2;
      
      public static var sleepingOverlap:Number = 0.02;
      
      public var gravity:Vector3D = new Vector3D(0,-0.98,0);
      
      public var colliders:Vector.<Collider>;
      
      private var _broad:IBroadPhase;
      
      private var _collisions:Vector.<ICollision>;
      
      private var _contacs:Vector.<Contact>;
      
      private var _contactData:Vector.<ContactData>;
      
      private var _numContacts:int;
      
      private var _dataIndex:int;
      
      public function Physics()
      {
         super();
         this.colliders = new Vector.<Collider>();
         this._collisions = new Vector.<ICollision>(Collider.SHAPE_BOX + Collider.SHAPE_MESH + 1,true);
         this._collisions[Collider.SHAPE_NULL | Collider.SHAPE_NULL] = new NullCollision();
         this._collisions[Collider.SHAPE_NULL | Collider.SHAPE_RAY] = new NullCollision();
         this._collisions[Collider.SHAPE_NULL | Collider.SHAPE_SPHERE] = new NullCollision();
         this._collisions[Collider.SHAPE_NULL | Collider.SHAPE_BOX] = new NullCollision();
         this._collisions[Collider.SHAPE_NULL | Collider.SHAPE_MESH] = new NullCollision();
         this._collisions[Collider.SHAPE_RAY | Collider.SHAPE_RAY] = new NullCollision();
         this._collisions[Collider.SHAPE_RAY | Collider.SHAPE_SPHERE] = new RaySphere();
         this._collisions[Collider.SHAPE_RAY | Collider.SHAPE_BOX] = new RayBox();
         this._collisions[Collider.SHAPE_RAY | Collider.SHAPE_MESH] = new RayMesh();
         this._collisions[Collider.SHAPE_SPHERE | Collider.SHAPE_SPHERE] = new SphereSphere();
         this._collisions[Collider.SHAPE_SPHERE | Collider.SHAPE_BOX] = new SphereBox();
         this._collisions[Collider.SHAPE_SPHERE | Collider.SHAPE_MESH] = new SphereMesh();
         this._collisions[Collider.SHAPE_BOX | Collider.SHAPE_BOX] = new BoxBox();
         this._collisions[Collider.SHAPE_BOX | Collider.SHAPE_MESH] = new BoxMesh();
         this._collisions[Collider.SHAPE_MESH | Collider.SHAPE_MESH] = new NullCollision();
         this._broad = new SweepAndPrune(this._collisions);
         this._contacs = new Vector.<Contact>(MAX_CONTACTS,true);
         this._contactData = new Vector.<ContactData>(MAX_CONTACTS,true);
      }
      
      public function step(iterations:int = 3, timeStep:Number = 0.05555555555555555) : void
      {
         this.updateColliders(timeStep);
         this.detectCollisions();
         if(iterations > 0)
         {
            this.solveCollisions(iterations);
            this.solveColliders();
         }
      }
      
      private function updateColliders(timeStep:Number) : void
      {
         var c:Collider = null;
         var collidersCount:int = int(this.colliders.length);
         for(var i:int = 0; i < collidersCount; i++)
         {
            c = this.colliders[i];
            c.numContacts = 0;
            c.contactGroups = 0;
            c.update(timeStep);
         }
      }
      
      private function detectCollisions() : void
      {
         this._numContacts = this._broad.test(this._contacs);
      }
      
      private function solveCollisions(precision:int) : void
      {
         var i:int = 0;
         var e:int = 0;
         var c:Contact = null;
         var s0:Collider = null;
         var s1:Collider = null;
         this._dataIndex = 0;
         for(i = 0; i < this._numContacts; i++)
         {
            c = this._contacs[i];
            c.preSolve();
            s0 = c.parent0;
            s1 = c.parent1;
            if(s0 != s1)
            {
               if(s0.collectContacts)
               {
                  if(!s0.contactData)
                  {
                     s0.contactData = new Vector.<ContactData>();
                  }
                  s0.contactData[s0.numContacts] = this.addData(c,s1);
               }
               if(s1.collectContacts)
               {
                  if(!s1.contactData)
                  {
                     s1.contactData = new Vector.<ContactData>();
                  }
                  s1.contactData[s1.numContacts] = this.addData(c,s0);
               }
               s0.contactGroups |= s1.groups;
               s1.contactGroups |= s0.groups;
               ++s0.numContacts;
               ++s1.numContacts;
            }
         }
         for(e = 0; e < precision; e++)
         {
            for(i = 0; i < this._numContacts; i++)
            {
               this._contacs[i].solve();
            }
         }
      }
      
      private function solveColliders() : void
      {
         var c:Collider = null;
         var position:Vector3D = null;
         var orientation:Vector3D = null;
         var displacement:Vector3D = null;
         var disp:Number = NaN;
         var x:Number = NaN;
         var y:Number = NaN;
         var z:Number = NaN;
         var w:Number = NaN;
         var fTx:Number = NaN;
         var fTy:Number = NaN;
         var fTz:Number = NaN;
         var fTwx:Number = NaN;
         var fTwy:Number = NaN;
         var fTwz:Number = NaN;
         var fTxx:Number = NaN;
         var fTxy:Number = NaN;
         var fTxz:Number = NaN;
         var fTyy:Number = NaN;
         var fTyz:Number = NaN;
         var fTzz:Number = NaN;
         var numColliders:int = int(this.colliders.length);
         for(var i:int = 0; i < numColliders; i++)
         {
            c = this.colliders[i];
            if(!(Boolean(c.parent) || c.isStatic))
            {
               position = c.position;
               orientation = c.orientation;
               displacement = c.displacement;
               position.x += displacement.x;
               position.y += displacement.y;
               position.z += displacement.z;
               disp = displacement.lengthSquared;
               displacement.x = 0;
               displacement.y = 0;
               displacement.z = 0;
               if(!(c.sleeping && disp < allowOverlaping || !c.enabled))
               {
                  x = orientation.x;
                  y = orientation.y;
                  z = orientation.z;
                  w = -orientation.w;
                  fTx = 2 * x;
                  fTy = 2 * y;
                  fTz = 2 * z;
                  fTwx = fTx * w;
                  fTwy = fTy * w;
                  fTwz = fTz * w;
                  fTxx = fTx * x;
                  fTxy = fTy * x;
                  fTxz = fTz * x;
                  fTyy = fTy * y;
                  fTyz = fTz * y;
                  fTzz = fTz * z;
                  raw[0] = 1 - (fTyy + fTzz);
                  raw[1] = fTxy - fTwz;
                  raw[2] = fTxz + fTwy;
                  raw[4] = fTxy + fTwz;
                  raw[5] = 1 - (fTxx + fTzz);
                  raw[6] = fTyz - fTwx;
                  raw[8] = fTxz - fTwy;
                  raw[9] = fTyz + fTwx;
                  raw[10] = 1 - (fTxx + fTyy);
                  raw[12] = position.x;
                  raw[13] = position.y;
                  raw[14] = position.z;
                  raw[15] = 1;
                  c.transform.copyRawDataFrom(raw);
                  if(c.pivot)
                  {
                     if(c.scaledPivot)
                     {
                        c.pivot.getScale(false,s);
                        c.pivot.world = c.transform;
                        c.pivot.transform.prependScale(s.x,s.y,s.z);
                     }
                     else
                     {
                        c.pivot.world = c.transform;
                     }
                  }
               }
            }
         }
      }
      
      public function rayCast(pos:Vector3D, dir:Vector3D, target:Collider, maxDistance:Number = 1000) : Contact
      {
         ray.position.copyFrom(pos);
         ray.dir.copyFrom(dir);
         ray.distance = maxDistance;
         var count:int = this.test(ray,target);
         if(count)
         {
            return this.contacts[0];
         }
         return null;
      }
      
      public function test(c0:Collider, c1:Collider, contactCount:int = 0) : int
      {
         c0.update(0);
         c1.update(0);
         if(c0.maxX < c1.minX || c0.minX > c1.maxX || c0.maxY < c1.minY || c0.minY > c1.maxY || c0.maxZ < c1.minZ || c0.minZ > c1.maxZ)
         {
            return contactCount;
         }
         if(c0.shape <= c1.shape)
         {
            contactCount = this._collisions[c0.shape | c1.shape].test(c0,c1,this._contacs,contactCount);
         }
         else
         {
            contactCount = this._collisions[c1.shape | c0.shape].test(c1,c0,this._contacs,contactCount);
         }
         return contactCount;
      }
      
      public function addCollider(collider:Collider) : Collider
      {
         if(this.colliders.indexOf(collider) != -1)
         {
            return null;
         }
         if(this._broad.addCollider(collider))
         {
            this.colliders.push(collider);
         }
         collider.gravity = this.gravity;
         return collider;
      }
      
      public function removeCollider(collider:Collider) : void
      {
         var index:int = this.colliders.indexOf(collider);
         if(index != -1)
         {
            this.colliders.splice(index,1);
         }
         this._broad.removeCollider(collider);
      }
      
      public function get numContacts() : int
      {
         return this._numContacts;
      }
      
      public function get contacts() : Vector.<Contact>
      {
         return this._contacs;
      }
      
      public function debug(contacts:Boolean = true, aabb:Boolean = true, count:int = -1) : void
      {
      }
      
      private function addData(info:Contact, collider:Collider) : ContactData
      {
         if(!this._contactData[this._dataIndex])
         {
            this._contactData[this._dataIndex] = new ContactData();
         }
         this._contactData[this._dataIndex].collider = collider;
         this._contactData[this._dataIndex].pivot = collider.pivot;
         this._contactData[this._dataIndex].info = info;
         return this._contactData[this._dataIndex++];
      }
      
      public function get axis() : int
      {
         return this._broad.axis;
      }
      
      public function set axis(value:int) : void
      {
         this._broad.axis = value;
      }
   }
}

