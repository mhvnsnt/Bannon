package flare.physics.test
{
   import flare.physics.*;
   import flare.physics.colliders.*;
   import flare.physics.geom.*;
   import flare.utils.*;
   import flash.geom.*;
   
   internal final class SAT3D
   {
      
      private static var numPoints:int;
      
      public static var collider0:IShape;
      
      public static var collider1:IShape;
      
      public static var depth:Number;
      
      public static var flags:uint;
      
      public static var swap:Boolean;
      
      private static var poolCount:int;
      
      private static const EPSILON:Number = 0.0001;
      
      private static const infoA:AxisInfo = new AxisInfo();
      
      private static const infoB:AxisInfo = new AxisInfo();
      
      private static const pointsA:Vector.<Vector3D> = new Vector.<Vector3D>(16,true);
      
      private static const pointsB:Vector.<Vector3D> = new Vector.<Vector3D>(16,true);
      
      private static const invAxis:Vector3D = new Vector3D();
      
      private static const vec:Vector3D = new Vector3D();
      
      private static var points:Vector.<Vector3D> = new Vector.<Vector3D>(16,true);
      
      public static const axis:Vector3D = new Vector3D();
      
      private static var sat:SAT3D = new SAT3D();
      
      private static const edge0:Vector3D = new Vector3D();
      
      private static const edge1:Vector3D = new Vector3D();
      
      private static const refPlane:Vector3D = new Vector3D();
      
      private static const clipPlane:Vector3D = new Vector3D();
      
      private static const pool:Vector.<Vector3D> = new Vector.<Vector3D>(16,true);
      
      public function SAT3D()
      {
         super();
         for(var i:int = 0; i < 16; i++)
         {
            points[i] = new Vector3D();
            pointsA[i] = new Vector3D();
            pointsB[i] = new Vector3D();
         }
      }
      
      public static function init(a:IShape, b:IShape) : void
      {
         collider0 = a;
         collider1 = b;
         depth = 1000000;
         axis.x = 0;
         axis.y = 0;
         axis.z = 0;
         flags = 0;
         swap = false;
      }
      
      public static function test(testAxis:Vector3D, testFlags:uint = 0) : Boolean
      {
         var len:Number = testAxis.x * testAxis.x + testAxis.y * testAxis.y + testAxis.z * testAxis.z;
         if(len < EPSILON)
         {
            return false;
         }
         if(len < 0.99 || len > 1.01)
         {
            len = 1 / Math.sqrt(len);
            vec.x = testAxis.x * len;
            vec.y = testAxis.y * len;
            vec.z = testAxis.z * len;
            testAxis = vec;
         }
         collider0.project(testAxis,infoA);
         collider1.project(testAxis,infoB);
         var m:Number = (infoA.max - infoA.min) * 0.5;
         var s:Number = (infoA.min + infoA.max) * 0.5;
         infoB.min -= m;
         infoB.max += m;
         var dmin:Number = infoB.min - s;
         var dmax:Number = infoB.max - s;
         if(dmin > 0 || dmax < 0)
         {
            return true;
         }
         if(dmin < 0)
         {
            dmin = -dmin;
         }
         if(dmax < dmin)
         {
            if(dmax < depth - EPSILON)
            {
               depth = dmax;
               axis.x = testAxis.x;
               axis.y = testAxis.y;
               axis.z = testAxis.z;
               flags = testFlags;
            }
         }
         else if(dmin < depth - EPSILON)
         {
            depth = dmin;
            axis.x = -testAxis.x;
            axis.y = -testAxis.y;
            axis.z = -testAxis.z;
            flags = testFlags;
         }
         return false;
      }
      
      public static function generateContacts(contacs:Vector.<Contact>, numContacts:int, c0:Collider = null, c1:Collider = null, transform:Matrix3D = null, normal:Vector3D = null) : int
      {
         var countA:int = 0;
         var countB:int = 0;
         var p:int = 0;
         var c:Contact = null;
         invAxis.x = -axis.x;
         invAxis.y = -axis.y;
         invAxis.z = -axis.z;
         if(transform)
         {
            Matrix3DUtils.deltaTransformVector(transform,axis,axis);
            countA = collider0.getSupportPoints(axis,pointsA);
            countB = collider1.getSupportPoints(invAxis,pointsB);
            for(p = 0; p < countB; p++)
            {
               Matrix3DUtils.transformVector(transform,pointsB[p],pointsB[p]);
            }
         }
         else
         {
            countA = collider0.getSupportPoints(axis,pointsA);
            countB = collider1.getSupportPoints(invAxis,pointsB);
         }
         if(countA == 0 || countB == 0)
         {
            return numContacts;
         }
         if(axis.x == 0 && axis.y == 0 && axis.z == 0)
         {
            return numContacts;
         }
         if(countA < countB)
         {
            contactsFaceFace(pointsA,countA,pointsB,countB);
         }
         else
         {
            contactsFaceFace(pointsB,countB,pointsA,countA);
         }
         for(var i:int = 0; i < numPoints; i++)
         {
            contacs[numContacts] = contacs[numContacts] || new Contact();
            c = contacs[numContacts++];
            c.normalX = axis.x;
            c.normalY = axis.y;
            c.normalZ = axis.z;
            c.depth = depth;
            c.overlap = -points[i].w;
            c.posX = points[i].x;
            c.posY = points[i].y;
            c.posZ = points[i].z;
            c.collider0 = c0 || collider0 as Collider;
            c.collider1 = c1 || collider1 as Collider;
            c.tri = collider1 as Triangle;
            c.edge = null;
         }
         return numContacts;
      }
      
      private static function contactsFaceFace(pointsA:Vector.<Vector3D>, countA:int, pointsB:Vector.<Vector3D>, countB:int) : void
      {
         var i2:int = 0;
         var b0:Vector3D = null;
         var b1:Vector3D = null;
         var j:int = 0;
         var temp:Vector.<Vector3D> = null;
         var j2:int = 0;
         var a0:Vector3D = null;
         var a1:Vector3D = null;
         var d0:Number = NaN;
         var d1:Number = NaN;
         var c:Vector3D = null;
         var t:Number = NaN;
         var p:Vector3D = null;
         poolCount = 0;
         edge0.x = pointsB[2].x - pointsB[0].x;
         edge0.y = pointsB[2].y - pointsB[0].y;
         edge0.z = pointsB[2].z - pointsB[0].z;
         edge1.x = pointsB[1].x - pointsB[0].x;
         edge1.y = pointsB[1].y - pointsB[0].y;
         edge1.z = pointsB[1].z - pointsB[0].z;
         cross(refPlane,edge1,edge0);
         refPlane.normalize();
         refPlane.w = -(refPlane.x * pointsB[0].x + refPlane.y * pointsB[0].y + refPlane.z * pointsB[0].z);
         for(var i:int = 0; i < countB; i++)
         {
            i2 = (i + 1) % countB;
            b0 = pointsB[i];
            b1 = pointsB[i2];
            edge0.x = b0.x - b1.x;
            edge0.y = b0.y - b1.y;
            edge0.z = b0.z - b1.z;
            cross(clipPlane,refPlane,edge0);
            clipPlane.normalize();
            clipPlane.w = -(clipPlane.x * b0.x + clipPlane.y * b0.y + clipPlane.z * b0.z);
            numPoints = 0;
            for(j = 0; j < countA; j++)
            {
               j2 = (j + 1) % countA;
               a0 = pointsA[j];
               a1 = pointsA[j2];
               d0 = a0.x * clipPlane.x + a0.y * clipPlane.y + a0.z * clipPlane.z + clipPlane.w;
               d1 = a1.x * clipPlane.x + a1.y * clipPlane.y + a1.z * clipPlane.z + clipPlane.w;
               if(d0 <= 0)
               {
                  a0.w = d0;
                  var _loc19_:int;
                  points[_loc19_ = numPoints++] = a0;
               }
               if(d0 * d1 < 0)
               {
                  pool[poolCount] = pool[poolCount] || new Vector3D();
                  c = pool[poolCount++];
                  t = d0 / (d0 - d1);
                  c.x = a0.x + (a1.x - a0.x) * t;
                  c.y = a0.y + (a1.y - a0.y) * t;
                  c.z = a0.z + (a1.z - a0.z) * t;
                  c.w = t;
                  points[_loc19_ = numPoints++] = c;
               }
            }
            countA = numPoints;
            temp = points;
            points = pointsA;
            pointsA = temp;
         }
         numPoints = 0;
         for(i = 0; i < countA; i++)
         {
            p = pointsA[i];
            p.w = p.x * refPlane.x + p.y * refPlane.y + p.z * refPlane.z + refPlane.w;
            if(p.w <= -EPSILON)
            {
               points[_loc19_ = numPoints++] = p;
            }
         }
      }
      
      private static function cross(out:Vector3D, a:Vector3D, b:Vector3D) : void
      {
         out.x = a.y * b.z - a.z * b.y;
         out.y = a.z * b.x - a.x * b.z;
         out.z = a.x * b.y - a.y * b.x;
      }
   }
}

