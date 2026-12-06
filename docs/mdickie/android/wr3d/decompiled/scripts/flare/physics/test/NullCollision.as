package flare.physics.test
{
   import flare.physics.Contact;
   import flare.physics.ICollision;
   import flare.physics.colliders.Collider;
   
   public class NullCollision implements ICollision
   {
      
      public function NullCollision()
      {
         super();
      }
      
      public function test(collider0:Collider, collider1:Collider, collisions:Vector.<Contact>, collisionCount:int) : int
      {
         return collisionCount;
      }
   }
}

