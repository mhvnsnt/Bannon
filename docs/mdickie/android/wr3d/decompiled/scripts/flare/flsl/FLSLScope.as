package flare.flsl
{
   import flash.geom.*;
   import flash.utils.*;
   
   public class FLSLScope extends FLSL
   {
      
      internal static var resultOps:Vector.<uint>;
      
      private static var root:FLSLScope;
      
      internal var parent:FLSLScope;
      
      internal var paramCount:int;
      
      internal var value:uint;
      
      internal var code:ByteArray;
      
      internal var globals:Vector.<FLSL> = new Vector.<FLSL>();
      
      internal var sources:Vector.<uint> = new Vector.<uint>();
      
      internal var names:Vector.<String> = new Vector.<String>();
      
      internal var locals:Vector.<uint> = new Vector.<uint>();
      
      internal var safeZone:int;
      
      public var params:Dictionary;
      
      public function FLSLScope(name:String = null)
      {
         super();
         this.name = name;
         this.code = new ByteArray();
         this.code.endian = Endian.LITTLE_ENDIAN;
         this.varType = NAMESPACE;
      }
      
      private static function isFloat(source:uint) : int
      {
         if(source == 0)
         {
            return 0;
         }
         var type:int = source >> 16 & 0x3F;
         return type >= TEMPORAL && type <= MATRIX || type >= INPUT && type <= OUTPUT ? type : 0;
      }
      
      public function bind(byteCode:ByteArray) : void
      {
         var type:String = null;
         var key:String = null;
         var value:String = null;
         var length:int = 0;
         byteCode.position = 0;
         byteCode.endian = Endian.LITTLE_ENDIAN;
         byteCode.position = 0;
         if(byteCode.length < 5 || byteCode.readMultiByte(4,"") != "FLSL")
         {
            throw new Error("Invalid FLSL file.");
         }
         var version:int = int(byteCode.readUnsignedByte());
         root = this;
         root.params = null;
         while(byteCode.bytesAvailable)
         {
            type = byteCode.readUTF();
            length = byteCode.readUnsignedInt() + byteCode.position;
            if(type == "def")
            {
               while(byteCode.position < length)
               {
                  key = byteCode.readUTF();
                  value = byteCode.readUTF();
                  FLSLEngine.defines[key] = value;
               }
            }
            else if(type == "smtc")
            {
               while(byteCode.position < length)
               {
                  key = byteCode.readUTF();
                  value = byteCode.readUTF();
                  FLSLEngine.semantics[key] = value;
               }
            }
            else if(type == "code")
            {
               this.varType = byteCode.readUnsignedByte();
               this.name = "topLevel";
               byteCode.readUTF();
               this.paramCount = byteCode.readUnsignedByte();
               this.read(byteCode);
            }
         }
         root = null;
      }
      
      private function read(bytes:ByteArray) : void
      {
         var name:String = null;
         var semantic:String = null;
         var type:int = 0;
         var size:int = 0;
         var length:int = 0;
         var f:FLSL = null;
         var ns:FLSLScope = null;
         var codeLength:int = int(bytes.readUnsignedInt());
         if(codeLength > 0)
         {
            bytes.readBytes(this.code,0,codeLength);
         }
         var passes:int = 0;
         var index:int = 0;
         if(this.varType == FUNCTION)
         {
            type = int(bytes.readUnsignedByte());
            name = bytes.readUTF();
            size = int(bytes.readUnsignedByte());
            length = int(bytes.readUnsignedByte());
            semantic = bytes.readUTF();
            this.value = type << 16 | size - 1 << 22 | length << 24;
         }
         loop0:
         while(true)
         {
            type = int(bytes.readUnsignedByte());
            switch(type)
            {
               case 255:
                  break loop0;
               case 254:
                  index += bytes.readUnsignedByte();
                  if(this.sources.length < index)
                  {
                     this.names.length = index;
                     this.globals.length = index;
                     this.sources.length = index;
                  }
                  break;
               case FUNCTION:
               case NAMESPACE:
               case TECHNIQUE:
               case PASS:
                  name = bytes.readUTF();
                  ns = null;
                  if(index < this.globals.length)
                  {
                     ns = this.globals[index] as FLSLScope;
                  }
                  if(!ns)
                  {
                     ns = new FLSLScope(name);
                  }
                  ns.parent = this;
                  ns.varType = type;
                  ns.paramCount = bytes.readUnsignedByte();
                  ns.read(bytes);
                  this.sources[index] = index | type << 16;
                  this.names[index] = ns.name;
                  this.globals[index] = ns;
                  index++;
                  if(ns.varType == PASS)
                  {
                     passes++;
                  }
                  break;
               default:
                  name = bytes.readUTF();
                  size = int(bytes.readUnsignedByte());
                  length = int(bytes.readUnsignedByte());
                  semantic = bytes.readUTF();
                  f = null;
                  if(index >= this.paramCount)
                  {
                     switch(type)
                     {
                        case PARAM:
                           f = new FLSLParam();
                           break;
                        case MATRIX:
                           f = new FLSLMatrix();
                           break;
                        case SAMPLER2D:
                           f = new FLSLSampler(null,FLSLSampler.TYPE_2D);
                           break;
                        case SAMPLERCUBE:
                           f = new FLSLSampler(null,FLSLSampler.TYPE_CUBE);
                           break;
                        case INPUT:
                           f = new FLSLInput();
                     }
                     if(f)
                     {
                        f.varType = type;
                        f.name = name;
                        f.semantic = semantic;
                        if(semantic.length == 0)
                        {
                           if(!this.params)
                           {
                              this.params = new Dictionary(true);
                           }
                           this.params[name] = f;
                           if(!root.params)
                           {
                              root.params = new Dictionary(true);
                           }
                           if(!root.params[name] || this == root)
                           {
                              root.params[name] = f;
                           }
                        }
                     }
                  }
                  this.names[index] = name;
                  this.sources[index] = index | type << 16 | size - 1 << 22 | length << 24;
                  this.globals[index] = f;
                  index++;
            }
         }
         this.safeZone = this.locals.length = this.sources.length;
      }
      
      private function getFirstTechnique(scope:FLSLScope) : FLSLScope
      {
         var s:FLSLScope = null;
         for(var i:int = 0; i < scope.globals.length; i++)
         {
            s = scope.globals[i] as FLSLScope;
            if(s)
            {
               if(s.varType == TECHNIQUE)
               {
                  return s;
               }
               s = this.getFirstTechnique(s);
               if(s)
               {
                  return s;
               }
            }
         }
         return null;
      }
      
      public function call(ns:String = "", params:Array = null) : uint
      {
         var result:uint = 0;
         var arr:Array = null;
         var fName:String = null;
         var func:FLSLScope = null;
         var n:int = 0;
         if(ns == null)
         {
            func = this.getFirstTechnique(this);
            if(func)
            {
               return this.call(func.name,params);
            }
            throw "Can not find any technique in " + this.name;
         }
         if(ns != "")
         {
            arr = ns.split(".");
            fName = arr.shift();
            func = this.getGlobal(fName) as FLSLScope;
            if(!func)
            {
               throw "Function \'" + ns + "\' not found on " + this + ".";
            }
            return func.call(arr.join("."),params);
         }
         var passCount:int = 0;
         if(!resultOps)
         {
            resultOps = new Vector.<uint>();
         }
         if(varType == TECHNIQUE)
         {
            for(n = 0; n < this.sources.length; n++)
            {
               if((this.sources[n] >> 16 & 0x3F) == PASS)
               {
                  if(FLSLEngine.currentPass == passCount)
                  {
                     result = FLSLEngine.call(this.globals[n] as FLSLScope,resultOps);
                  }
                  passCount++;
               }
            }
         }
         if(varType != TECHNIQUE || passCount == 0 && FLSLEngine.currentPass == 0)
         {
            result = FLSLEngine.call(this,resultOps,params);
         }
         return result;
      }
      
      internal function get(i:int) : uint
      {
         var r:uint = this.locals[i];
         if(!r)
         {
            throw "Can not found a reference (" + i + ") in " + this.name;
         }
         return r;
      }
      
      internal function getIndex(name:String) : int
      {
         var len:int = int(this.names.length);
         for(var i:int = 0; i < len; i++)
         {
            if(this.names[i] == name)
            {
               return i;
            }
         }
         return -1;
      }
      
      private function getGlobal(name:String) : FLSL
      {
         var len:int = int(this.globals.length);
         for(var i:int = 0; i < len; i++)
         {
            if(Boolean(this.globals[i]) && this.globals[i].name == name)
            {
               return this.globals[i];
            }
         }
         return null;
      }
      
      public function getScope(ns:String) : FLSLScope
      {
         if(ns == null)
         {
            return this.getFirstTechnique(this);
         }
         var arr:Array = ns.split(".");
         var fName:String = arr.shift();
         var func:FLSLScope = this.getGlobal(fName) as FLSLScope;
         if(arr.length == 0)
         {
            return func;
         }
         if(func)
         {
            return func.getScope(arr.join("."));
         }
         return null;
      }
      
      internal function getPasses(ns:String) : int
      {
         var s:FLSLScope = null;
         if(!ns)
         {
            s = this.getFirstTechnique(this);
         }
         else
         {
            s = this.getScope(ns);
         }
         if(!s)
         {
            return 0;
         }
         var count:int = 0;
         for(var n:int = 0; n < s.sources.length; n++)
         {
            if((s.sources[n] >> 16 & 0x3F) == PASS)
            {
               count++;
            }
         }
         if(count == 0)
         {
            count = 1;
         }
         return count;
      }
      
      public function createRegisterFromParam(param:FLSLParam) : uint
      {
         var source:uint = uint(0 | PARAM << 16 | 3 << 22 | param.length << 24);
         return FLSLEngine.alloc(param.name || "temp",source,param);
      }
      
      public function getRegister(register:uint, mask:String = "xyzw", offset:int = 0) : uint
      {
         return FLSLEngine.getNewRegisterOffset(FLSLEngine.getNewRegisterFromMask(register,strToMask(mask),mask.length),offset);
      }
      
      public function getRegisterByName(name:String, mask:String = "xyzw", offset:int = 0) : uint
      {
         var reg:uint = 0;
         var arr:Array = name.split(".");
         var fName:String = arr.shift();
         var func:FLSLScope = this.getGlobal(fName) as FLSLScope;
         if(arr.length == 0)
         {
            reg = this.locals[this.getIndex(fName)];
            if(reg == 0)
            {
               reg = this.locals[this.getIndex(fName)];
               throw name + " is not initialized!.";
            }
            return this.getRegister(reg,mask,offset);
         }
         return func.getRegisterByName(arr.join("."),mask,offset);
      }
      
      public function print(level:int = 0, index:int = 0, out:String = "") : String
      {
         var end:String = "\n";
         var space:String = "";
         var i:int = 0;
         while(i < level)
         {
            space += "    ";
            i++;
         }
         out = space + index + " (" + typeToStr(varType) + ") " + this.name + " - " + this.code.length + " bytes\n";
         for(var e:int = 0; e < this.sources.length; e++)
         {
            if(this.globals[e] is FLSLScope)
            {
               out += FLSLScope(this.globals[e]).print(level + 1,e,out) + end;
            }
            else if(this.globals[e])
            {
               out += space + "    " + e + " " + this.globals[e] + end;
            }
            else if(varType != FUNCTION && Boolean(this.sources[e]))
            {
               out += space + "    " + e + " (" + typeToStr(this.sources[e] >> 16 & 0x3F) + ") " + this.names[e] + end;
            }
         }
         return out.substr(0,-1);
      }
      
      override public function toString() : String
      {
         var n:String = name;
         var p:FLSLScope = this.parent;
         while(p)
         {
            n = p.name + "." + n;
            p = p.parent;
         }
         return "(" + typeToStr(varType) + ") " + n;
      }
      
      public function getTechniqueNames() : Array
      {
         var scope:FLSLScope = null;
         var out:Array = [];
         for(var i:int = 0; i < this.globals.length; i++)
         {
            if(this.globals[i])
            {
               if(this.globals[i].varType == TECHNIQUE)
               {
                  out.push(this.globals[i].name);
               }
               scope = this.globals[i] as FLSLScope;
               if(scope)
               {
                  out = out.concat(scope.getTechniqueNames());
               }
            }
         }
         return out;
      }
   }
}

