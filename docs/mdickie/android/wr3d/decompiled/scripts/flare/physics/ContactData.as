package flare.physics
{
   import flare.core.Pivot3D;
   import flare.physics.colliders.Collider;
   
   public class ContactData
   {
      
      public var collider:Collider;
      
      public var pivot:Pivot3D;
      
      public var info:Contact;
      
      public function ContactData()
      {
         super();
      }
   }
}

