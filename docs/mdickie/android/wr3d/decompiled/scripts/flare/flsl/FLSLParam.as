package flare.flsl
{
   public class FLSLParam extends FLSL
   {
      
      public var value:Vector.<Number>;
      
      public var length:int;
      
      public var format:String;
      
      public var min:Number = 0;
      
      public var max:Number = 0;
      
      public var order:int = 0;
      
      public var ui:String;
      
      public function FLSLParam(value:Vector.<Number> = null, length:int = 1)
      {
         super();
         this.varType = PARAM;
         this.value = value;
         this.length = length;
      }
      
      public function clone() : FLSLParam
      {
         var p:FLSLParam = new FLSLParam();
         if(semantic != "")
         {
            p.value = this.value;
         }
         else if(this.value)
         {
            p.value = this.value.concat();
         }
         p.length = this.length;
         p.format = this.format;
         p.min = this.min;
         p.max = this.max;
         p.name = name;
         p.varType = varType;
         p.semantic = semantic;
         p.order = this.order;
         p.ui = this.ui;
         return p;
      }
   }
}

