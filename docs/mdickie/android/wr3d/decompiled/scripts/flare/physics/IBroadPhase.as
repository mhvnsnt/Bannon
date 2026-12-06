package flare.physics
{
   import flare.physics.colliders.Collider;
   
   internal interface IBroadPhase
   {
      
      function addCollider(param1:Collider) : Boolean;
      
      function removeCollider(param1:Collider) : Boolean;
      
      function test(param1:Vector.<Contact>) : int;
      
      function set axis(param1:int) : void;
      
      function get axis() : int;
   }
}

