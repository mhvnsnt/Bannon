package flare.physics
{
   import flare.physics.colliders.Collider;
   
   public interface ICollision
   {
      
      function test(param1:Collider, param2:Collider, param3:Vector.<Contact>, param4:int) : int;
   }
}

