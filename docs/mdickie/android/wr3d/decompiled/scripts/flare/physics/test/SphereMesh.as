package flare.physics.test
{
   import flare.physics.*;
   import flare.physics.colliders.*;
   import flare.physics.geom.*;
   import flare.utils.*;
   import flash.geom.*;
   
   public class SphereMesh implements ICollision
   {
      
      private static const pIPoint:Vector3D = new Vector3D();
      
      private static const sIPoint:Vector3D = new Vector3D();
      
      private static const list:Vector.<Vector.<Triangle>> = new Vector.<Vector.<Triangle>>();
      
      private static const bvhList:Vector.<BVH> = new Vector.<BVH>(1024,true);
      
      private static const out:Vector3D = new Vector3D();
      
      private static const normal:Vector3D = new Vector3D();
      
      private static const pos:Vector3D = new Vector3D();
      
      private static var refIndex:uint = 0;
      
      public function SphereMesh()
      {
         super();
      }
      
      public function test(collider0:Collider, collider1:Collider, collisions:Vector.<Contact>, collisionCount:int) : int
      {
         var overlap:Number = NaN;
         var tris:Vector.<Triangle> = null;
         var count:int = 0;
         var i:int = 0;
         var tri:Triangle = null;
         var nrm:Vector3D = null;
         var dist:Number = NaN;
         var edge:Edge = null;
         var c:Contact = null;
         var dx:Number = NaN;
         var dy:Number = NaN;
         var dz:Number = NaN;
         var front:Boolean = false;
         var _loc29_:Number = refIndex + 1;
         refIndex = _loc29_;
         refIndex &= 16777215;
         var b0:SphereCollider = collider0 as SphereCollider;
         var b1:MeshCollider = collider1 as MeshCollider;
         Matrix3DUtils.transformVector(b1.invTransform,b0.position,out);
         var listCount:int = b1.bvh.intersectSphere(out,b0.radius,bvhList);
         for(var l:int = 0; l < listCount; l++)
         {
            list[l] = bvhList[l].tris;
         }
         var px:Number = out.x;
         var py:Number = out.y;
         var pz:Number = out.z;
         var rad:Number = b0.radius;
         var twoSided:Number = -rad;
         for(var s:int = 0; s < listCount; s++)
         {
            tris = list[s];
            count = int(tris.length);
            for(i = 0; i < count; i++)
            {
               tri = tris[i];
               if(tri.ref != refIndex)
               {
                  tri.ref = refIndex;
                  nrm = tri.n;
                  dist = nrm.x * px + nrm.y * py + nrm.z * pz + nrm.w;
                  edge = null;
                  if(dist < rad && dist > twoSided)
                  {
                     pIPoint.x = px - nrm.x * dist;
                     pIPoint.y = py - nrm.y * dist;
                     pIPoint.z = pz - nrm.z * dist;
                     if(tri.isPoint(pIPoint.x,pIPoint.y,pIPoint.z))
                     {
                        if(dist > 0)
                        {
                           normal.x = nrm.x;
                           normal.y = nrm.y;
                           normal.z = nrm.z;
                           overlap = rad - dist;
                        }
                        else
                        {
                           normal.x = -nrm.x;
                           normal.y = -nrm.y;
                           normal.z = -nrm.z;
                           overlap = rad + dist;
                        }
                     }
                     else
                     {
                        edge = tri.closetPoint(pIPoint,pIPoint);
                        dx = px - pIPoint.x;
                        dy = py - pIPoint.y;
                        dz = pz - pIPoint.z;
                        front = dist > 0 ? true : false;
                        dist = dx * dx + dy * dy + dz * dz;
                        if(dist > rad * rad)
                        {
                           continue;
                        }
                        if(!edge || edge.valid)
                        {
                           normal.x = px - pIPoint.x;
                           normal.y = py - pIPoint.y;
                           normal.z = pz - pIPoint.z;
                           normal.normalize();
                        }
                        else if(front)
                        {
                           normal.x = nrm.x;
                           normal.y = nrm.y;
                           normal.z = nrm.z;
                        }
                        else
                        {
                           normal.x = -nrm.x;
                           normal.y = -nrm.y;
                           normal.z = -nrm.z;
                        }
                        overlap = rad - Math.sqrt(dist);
                     }
                     if(!collisions[collisionCount])
                     {
                        collisions[collisionCount] = new Contact();
                     }
                     c = collisions[collisionCount++];
                     pos.x = px - normal.x * (rad - overlap);
                     pos.y = py - normal.y * (rad - overlap);
                     pos.z = pz - normal.z * (rad - overlap);
                     Matrix3DUtils.transformVector(b1.transform,pos,pos);
                     c.posX = pos.x;
                     c.posY = pos.y;
                     c.posZ = pos.z;
                     Matrix3DUtils.deltaTransformVector(b1.transform,normal,normal);
                     c.normalX = normal.x;
                     c.normalY = normal.y;
                     c.normalZ = normal.z;
                     c.overlap = overlap;
                     c.depth = overlap;
                     c.collider0 = collider0;
                     c.collider1 = collider1;
                     c.tri = tri;
                     c.edge = edge;
                  }
               }
            }
         }
         return collisionCount;
      }
   }
}

