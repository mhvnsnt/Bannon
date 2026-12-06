package flare.flsl
{
   public class FLSLInput extends FLSL
   {
      
      public var attribute:int;
      
      public var format:String;
      
      public function FLSLInput()
      {
         super();
         this.varType = INPUT;
      }
      
      public function clone() : FLSLInput
      {
         var i:FLSLInput = new FLSLInput();
         i.name = name;
         i.varType = varType;
         i.semantic = semantic;
         i.attribute = this.attribute;
         i.format = this.format;
         return i;
      }
   }
}

