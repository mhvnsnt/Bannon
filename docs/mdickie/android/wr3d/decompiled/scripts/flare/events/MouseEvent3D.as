package flare.events
{
   import flare.collisions.CollisionInfo;
   import flash.events.Event;
   
   public class MouseEvent3D extends Event
   {
      
      public static const CLICK:String = "click";
      
      public static const MOUSE_DOWN:String = "mouseDown";
      
      public static const MOUSE_MOVE:String = "mouseMove";
      
      public static const MOUSE_OUT:String = "mouseOut";
      
      public static const MOUSE_OVER:String = "mouseOver";
      
      public static const MOUSE_UP:String = "mouseUp";
      
      public static const MOUSE_WHEEL:String = "mouseWheel";
      
      public var info:CollisionInfo = new CollisionInfo();
      
      public function MouseEvent3D(type:String, info:CollisionInfo = null)
      {
         this.info = info;
         super(type);
      }
      
      override public function clone() : Event
      {
         return new MouseEvent3D(type,this.info);
      }
      
      override public function toString() : String
      {
         return "[MouseEvent3D type=\"" + type + "\"]";
      }
   }
}

