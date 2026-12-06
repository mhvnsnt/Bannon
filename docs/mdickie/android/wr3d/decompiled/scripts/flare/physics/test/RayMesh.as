package flare.physics.test
{
   import flare.physics.*;
   import flare.physics.colliders.*;
   import flare.physics.geom.*;
   import flash.geom.*;
   
   public class RayMesh implements ICollision
   {
      
      private static var refIndex:uint;
      
      private static const EPSILON:Number = 0.0001;
      
      private static const raw:Vector.<Number> = new Vector.<Number>(16,true);
      
      private static const dir:Vector3D = new Vector3D();
      
      private static const pos:Vector3D = new Vector3D();
      
      private static var pIPoint:Vector3D = new Vector3D();
      
      private static var list:Vector.<Vector.<Triangle>> = new Vector.<Vector.<Triangle>>();
      
      private static var bvhList:Vector.<BVH> = new Vector.<BVH>(100);
      
      public function RayMesh()
      {
         super();
      }
      
      private static function deltaTransformVector(raw:Vector.<Number>, vector:Vector3D, out:Vector3D) : void
      {
         var x:Number = vector.x;
         var y:Number = vector.y;
         var z:Number = vector.z;
         out.x = x * raw[0] + y * raw[4] + z * raw[8];
         out.y = x * raw[1] + y * raw[5] + z * raw[9];
         out.z = x * raw[2] + y * raw[6] + z * raw[10];
      }
      
      private static function transformVector(raw:Vector.<Number>, vector:Vector3D, out:Vector3D) : void
      {
         var x:Number = vector.x;
         var y:Number = vector.y;
         var z:Number = vector.z;
         out.x = x * raw[0] + y * raw[4] + z * raw[8] + raw[12];
         out.y = x * raw[1] + y * raw[5] + z * raw[9] + raw[13];
         out.z = x * raw[2] + y * raw[6] + z * raw[10] + raw[14];
      }
      
      public function test(collider0:Collider, collider1:Collider, collisions:Vector.<Contact>, collisionCount:int) : int
      {
         var triangle:Triangle = null;
         var tris:Vector.<Triangle> = null;
         var count:int = 0;
         var i:int = 0;
         var tri:Triangle = null;
         var nrm:Vector3D = null;
         var dist:Number = NaN;
         var c:Contact = null;
         var _loc20_:Number = refIndex + 1;
         refIndex = _loc20_;
         refIndex &= 16777215;
         var ray:RayCollider = collider0 as RayCollider;
         var mesh:MeshCollider = collider1 as MeshCollider;
         mesh.invTransform.copyRawDataTo(raw);
         transformVector(raw,ray.position,pos);
         deltaTransformVector(raw,ray.dir,dir);
         var listCount:int = mesh.bvh.intersectRay(pos,dir,bvhList);
         if(list.length < listCount)
         {
            list.length = listCount;
         }
         for(var l:int = 0; l < listCount; l++)
         {
            list[l] = bvhList[l].tris;
         }
         var triangleDistance:Number = ray.distance;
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
                  dist = -(nrm.x * pos.x + nrm.y * pos.y + nrm.z * pos.z + nrm.w) / (nrm.x * dir.x + nrm.y * dir.y + nrm.z * dir.z);
                  if(dist > 0 && dist < triangleDistance)
                  {
                     pIPoint.x = pos.x + dir.x * dist;
                     pIPoint.y = pos.y + dir.y * dist;
                     pIPoint.z = pos.z + dir.z * dist;
                     if(tri.isPoint(pIPoint.x,pIPoint.y,pIPoint.z))
                     {
                        triangleDistance = dist;
                        triangle = tri;
                     }
                  }
               }
            }
         }
         if(triangle)
         {
            collisions[collisionCount] = collisions[collisionCount] || new Contact();
            c = collisions[collisionCount++];
            c.posX = ray.position.x + ray.dir.x * triangleDistance;
            c.posY = ray.position.y + ray.dir.y * triangleDistance;
            c.posZ = ray.position.z + ray.dir.z * triangleDistance;
            c.normalX = triangle.n.x;
            c.normalY = triangle.n.y;
            c.normalZ = triangle.n.z;
            c.overlap = 0;
            c.depth = 0;
            c.collider0 = collider0;
            c.collider1 = collider1;
            c.tri = triangle;
            c.edge = null;
         }
         return collisionCount;
      }
   }
}

