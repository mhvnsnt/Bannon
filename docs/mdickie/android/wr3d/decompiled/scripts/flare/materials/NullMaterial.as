package flare.materials
{
   import flare.flsl.FLSLMaterial;
   import flare.flsl.FLSLProgram;
   import flash.utils.ByteArray;
   
   public class NullMaterial extends FLSLMaterial
   {
      
      private static var _programs:Vector.<FLSLProgram>;
      
      private static var flsl:Class = NullMaterial_flsl;
      
      private static var data:ByteArray = new flsl();
      
      public function NullMaterial(name:String = "nullMaterial")
      {
         super(name,data,"main");
      }
      
      public static function get programs() : Vector.<FLSLProgram>
      {
         if(!_programs)
         {
            _programs = new NullMaterial().programs;
         }
         return _programs;
      }
   }
}

