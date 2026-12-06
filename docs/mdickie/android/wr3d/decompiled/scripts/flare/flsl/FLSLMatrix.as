package flare.flsl
{
   import flash.geom.Matrix3D;
   
   public class FLSLMatrix extends FLSL
   {
      
      public var value:Matrix3D;
      
      public function FLSLMatrix(value:Matrix3D = null)
      {
         super();
         this.varType = MATRIX;
         this.value = value;
      }
      
      public function clone() : FLSLMatrix
      {
         var m:FLSLMatrix = new FLSLMatrix(this.value);
         m.name = name;
         m.varType = varType;
         m.semantic = semantic;
         return m;
      }
   }
}

