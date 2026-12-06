package flare.flsl
{
   import flash.utils.*;
   
   internal class FLSLRegister extends FLSL
   {
      
      private static const _sizes:Array = [0,1,3,7,15];
      
      private var maxRegisters:int;
      
      public var memory:Vector.<int>;
      
      public var addr:Dictionary;
      
      public function FLSLRegister()
      {
         super();
      }
      
      private static function fill(v:int) : String
      {
         for(var value:String = v.toString(2); value.length < 4; )
         {
            value = "0" + value;
         }
         return value;
      }
      
      public function reset(name:String, maxRegisters:int = 0) : void
      {
         this.name = name;
         this.maxRegisters = maxRegisters;
         this.memory = new Vector.<int>(maxRegisters);
         this.addr = new Dictionary(true);
      }
      
      public function dispose() : void
      {
         this.memory = null;
         this.addr = null;
      }
      
      public function alloc(v:uint) : int
      {
         var start:int = 0;
         var count:int = 0;
         var offset:int = 0;
         var semantic:String = null;
         var mem:int = 0;
         var reg:int = 0;
         var source:int = FLSLEngine.getSourceAddress(v & 0xFFFF);
         if(FLSLEngine.globals[source])
         {
            semantic = FLSLEngine.globals[source].semantic;
         }
         if(Boolean(semantic) && Boolean(semantic != "") && this.addr[semantic] != undefined)
         {
            this.addr[source] = this.addr[semantic];
            return -1;
         }
         if(this.addr[source] != undefined)
         {
            return -1;
         }
         var fill:Boolean = false;
         var size:int = FLSLEngine.getSourceSize(source);
         var length:int = FLSLEngine.getSourceLength(source);
         var type:int = FLSLEngine.getRegisterType(v);
         if(type == INPUT || type == PARAM || type == SAMPLER2D || type == SAMPLERCUBE)
         {
            fill = true;
         }
         var address:int = 0;
         var a:int = 0;
         while(a < this.memory.length * 4 && count != size * length)
         {
            start = address / 4;
            for(offset = address % 4; this.memory.length <= start; )
            {
               ++this.memory.length;
            }
            mem = this.memory[start];
            reg = _sizes[size] << offset;
            if(size <= 4 - offset && (mem ^ reg & mem) == mem)
            {
               count += size;
               if(size >= 3 || fill)
               {
                  address += 4;
               }
               else
               {
                  address += size;
               }
            }
            else
            {
               if(size >= 3 || fill)
               {
                  address += 4;
               }
               else
               {
                  address++;
               }
               a = address;
               count = 0;
            }
         }
         if(a / 4 >= this.maxRegisters)
         {
            ++this.memory.length;
         }
         this.addr[source] = a;
         if(semantic)
         {
            this.addr[semantic] = a;
         }
         count = 0;
         while(count != size * length)
         {
            start = a / 4;
            offset = a % 4;
            if(fill)
            {
               this.memory[start] = 15;
            }
            else
            {
               this.memory[start] |= _sizes[size] << offset;
            }
            if(size >= 3)
            {
               a += 4;
            }
            else
            {
               a += size;
            }
            count += size;
         }
         return this.addr[source];
      }
      
      public function free(v:uint) : void
      {
         var start:int = 0;
         var offset:int = 0;
         var count:int = 0;
         var source:int = FLSLEngine.getSourceAddress(v & 0xFFFF);
         if(this.addr[source] == undefined)
         {
            return;
         }
         var size:int = FLSLEngine.getSourceSize(v & 0xFFFF);
         var length:int = FLSLEngine.getSourceLength(v & 0xFFFF);
         var address:int = int(this.addr[source]);
         while(count != size * length)
         {
            start = address / 4;
            offset = address % 4;
            this.memory[start] |= _sizes[size] << offset;
            this.memory[start] -= _sizes[size] << offset;
            if(size >= 3)
            {
               address += 4;
            }
            else
            {
               address += size;
            }
            count += size;
         }
         this.addr[source] = undefined;
      }
   }
}

