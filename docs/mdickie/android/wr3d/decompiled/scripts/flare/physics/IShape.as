package flare.physics
{
   import flare.physics.test.AxisInfo;
   import flash.geom.Vector3D;
   
   public interface IShape
   {
      
      function project(param1:Vector3D, param2:AxisInfo) : void;
      
      function getSupportPoints(param1:Vector3D, param2:Vector.<Vector3D>) : int;
   }
}

