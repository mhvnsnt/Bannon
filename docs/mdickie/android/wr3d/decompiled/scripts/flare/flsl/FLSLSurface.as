package flare.flsl
{
   import flare.core.Surface3D;
   
   public class FLSLSurface extends FLSL
   {
      
      public var value:Surface3D;
      
      public function FLSLSurface(value:Surface3D = null)
      {
         super();
         this.varType = SURFACE;
         this.value = value;
      }
   }
}

