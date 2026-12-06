package flare.core
{
   import flare.materials.Material3D;
   
   public interface IDrawable
   {
      
      function draw(param1:Boolean = true, param2:Material3D = null) : void;
      
      function get inView() : Boolean;
   }
}

