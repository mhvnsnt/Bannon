package flare.flsl
{
   import flash.display3D.*;
   import flash.geom.*;
   import flash.utils.*;
   
   internal class FLSLEngine extends FLSL
   {
      
      private static var stackCalls:Vector.<FLSLScope>;
      
      private static var stack:Vector.<uint>;
      
      private static var calls:Dictionary;
      
      internal static var outputVertex:uint;
      
      internal static var outputFragment:uint;
      
      internal static var currentPass:int;
      
      private static var _state:String;
      
      private static var _firstRead:Array;
      
      private static var _currBytes:ByteArray;
      
      private static var _write:Dictionary;
      
      public static var semantics:Dictionary = new Dictionary();
      
      public static var defines:Dictionary = new Dictionary();
      
      public static var globals:Vector.<FLSL> = new Vector.<FLSL>(1);
      
      public static var sources:Vector.<uint> = new Vector.<uint>(1);
      
      public static var names:Vector.<String> = new Vector.<String>(1);
      
      public static var states:Vector.<int> = new Vector.<int>(1);
      
      public static var indirect:Vector.<uint> = new Vector.<uint>(1);
      
      public static var float:Vector.<Number> = new Vector.<Number>(1);
      
      private static var srcCount:int = 1;
      
      private static var floatCount:int = 1;
      
      private static var indirectCount:int = 1;
      
      private static var lastLine:int = -1;
      
      private static var lastPos:int = -1;
      
      private static const evalValues:Vector.<Number> = new Vector.<Number>(4,true);
      
      private static var _registers:Vector.<FLSLRegister> = new Vector.<FLSLRegister>(7,true);
      
      private static const UP:int = 1 | 1 << 2 | 1 << 4 | 1 << 6;
      
      private static const FULL:int = 0 | 1 << 2 | 2 << 4 | 3 << 6;
      
      private static const DIRECT:int = 0;
      
      private static const INDIRECT:int = 1 << 7;
      
      private static const F_MASK1:uint = 1;
      
      private static const F_MASK3:uint = 2;
      
      private static const F_MASK4:uint = 4;
      
      private static const M_XYZW:int = FULL;
      
      private static const M_XYZ:int = 0 | 1 << 2 | 2 << 4;
      
      private static const M_XY:int = 0 | 1 << 2;
      
      private static const M_X:int = 0;
      
      private static const MASK_XYZ:int = 3 | 3 << 2 | 3 << 4;
      
      private static const MASK_XY:int = 3 | 3 << 2;
      
      private static const MASK_X:int = 3;
      
      private static const SAMPLER_FORMAT_SHIFT:uint = 8;
      
      private static const SAMPLER_TYPE_SHIFT:uint = 12;
      
      private static const SAMPLER_SPECIAL_SHIFT:uint = 16;
      
      private static const SAMPLER_WRAP_SHIFT:uint = 20;
      
      private static const SAMPLER_MIPMAP_SHIFT:uint = 24;
      
      private static const SAMPLER_FILTER_SHIFT:uint = 28;
      
      _registers[R_INPUT] = new FLSLRegister();
      _registers[R_CONSTANT] = new FLSLRegister();
      _registers[R_TEMPORAL] = new FLSLRegister();
      _registers[R_OUTPUT] = new FLSLRegister();
      _registers[R_INTERPOLATED] = new FLSLRegister();
      _registers[R_SAMPLER] = new FLSLRegister();
      _registers[R_DEPTH] = new FLSLRegister();
      
      public function FLSLEngine()
      {
         super();
      }
      
      public static function call(scope:FLSLScope, out:Vector.<uint>, params:Array = null) : uint
      {
         var r:int = 0;
         if(params)
         {
            r = 0;
            while(r < scope.paramCount)
            {
               scope.locals[r] = params[r];
               r++;
            }
         }
         if(!stack)
         {
            stack = new Vector.<uint>();
         }
         if(!calls)
         {
            calls = new Dictionary();
         }
         lastLine = -1;
         lastPos = -1;
         stackCalls = new Vector.<FLSLScope>();
         outputVertex = 0;
         outputFragment = 0;
         if(scope.parent)
         {
            callFW(scope.parent,out);
         }
         execute(scope,out);
         return stack.length ? stack[stack.length - 1] : 0;
      }
      
      private static function callFW(scope:FLSLScope, out:Vector.<uint>) : void
      {
         if(scope.parent)
         {
            callFW(scope.parent,out);
         }
         if(!calls[scope.code])
         {
            execute(scope,out);
         }
      }
      
      public static function alloc(name:String, source:uint, global:FLSL = null) : uint
      {
         var dataIndex:int = 0;
         var param:FLSLParam = null;
         var type:int = source >> 16 & 0x3F;
         var size:int = source >> 22 & 3;
         var len:int = source >> 24 & 0xFF;
         if(len == 0)
         {
            len = 1;
         }
         switch(type)
         {
            case OUTPUT:
            case MATRIX:
            case PARAM:
            case CONST:
            case INPUT:
            case INTERPOLATED:
            case TEMPORAL:
            case OUTPUT:
               dataIndex = floatCount;
               floatCount += (size + 1) * len;
               if(float.length < floatCount)
               {
                  float.length = floatCount;
               }
               break;
            case SAMPLER2D:
            case SAMPLERCUBE:
               dataIndex = srcCount;
         }
         var start:int = srcCount;
         for(var i:int = 0; i < len; i++)
         {
            globals[srcCount] = global;
            sources[srcCount] = dataIndex | type << 16 | size << 22 | i << 24;
            names[srcCount] = name;
            states[srcCount] = STATE_UNDEFINED;
            var _loc13_:int = int(srcCount + 1);
            srcCount = _loc13_;
         }
         if(type == CONST && !isNaN(Number(name)))
         {
            float[dataIndex] = Number(name);
            states[start] = STATE_INIT;
         }
         else if(type == INPUT)
         {
            states[start] = STATE_INIT;
         }
         else if(global is FLSLParam)
         {
            param = global as FLSLParam;
            param.format = "float" + (size + 1);
            param.length = len;
            if(param.value)
            {
               i = 0;
               while(i < param.value.length)
               {
                  float[dataIndex + i] = param.value[i];
                  i++;
               }
               states[start] = STATE_USER_DEFINED;
            }
         }
         else if(type == SAMPLER2D && Boolean(FLSLSampler(global).value))
         {
            states[start] = STATE_USER_DEFINED;
         }
         else if(type == SAMPLERCUBE && Boolean(FLSLSampler(global).value))
         {
            states[start] = STATE_USER_DEFINED;
         }
         if(srcCount >= 65535)
         {
            error(null,"Out of memory.");
         }
         var mask:int = FULL;
         if(size == 1)
         {
            mask = M_XY;
         }
         if(size == 2)
         {
            mask = M_XYZ;
         }
         if(size == 3 || type == INPUT)
         {
            mask = FULL;
         }
         return start | mask << 16 | size << 24;
      }
      
      public static function execute(scope:FLSLScope, out:Vector.<uint>) : uint
      {
         var i:* = 0;
         var e:int = 0;
         var curr:FLSLScope = null;
         var func:FLSLScope = null;
         var param:FLSLParam = null;
         var dest:uint = 0;
         var src0:uint = 0;
         var src1:uint = 0;
         var temp:uint = 0;
         var code:ByteArray = null;
         var id:int = 0;
         var levels:* = 0;
         var prop:String = null;
         var propName:String = null;
         var propvalue:String = null;
         var global:FLSL = null;
         var jumpTo:int = 0;
         var debugCount:* = 0;
         var debugData:String = null;
         var agal:int = 0;
         var count:int = 0;
         var val:int = 0;
         var addr:uint = 0;
         var reg:uint = 0;
         var res:String = null;
         var regSize:int = 0;
         var regType:int = 0;
         var regValues:Array = null;
         var s:int = 0;
         for(i = scope.paramCount; i < scope.sources.length; i++)
         {
            if(scope.sources[i])
            {
               scope.locals[i] = alloc(scope.names[i],scope.sources[i],scope.globals[i]);
            }
         }
         if(scope.varType != FUNCTION && Boolean(calls[scope.code]))
         {
            error(scope,"Namespaces can not be executed multiple times.");
         }
         calls[scope.code] = true;
         stackCalls.push(scope);
         var verbose:Boolean = false;
         code = scope.code;
         code.position = 0;
         while(code.bytesAvailable > 0)
         {
            if(!curr)
            {
               curr = scope;
            }
            id = int(code.readUnsignedByte());
            switch(id)
            {
               case NULL:
                  stack.push(0);
                  break;
               case GET:
                  e = int(code.readUnsignedByte());
                  if(verbose)
                  {
                     trace("\tget",e,registerToStr(curr.get(e)));
                  }
                  if(!curr.locals[e])
                  {
                     error(curr,"Can not find reference to " + e + ".");
                  }
                  stack.push(curr.get(e));
                  curr = scope;
                  break;
               case GET_NS:
                  curr = curr.globals[code.readUnsignedByte()] as FLSLScope;
                  if(!calls[curr.code])
                  {
                     execute(curr,out);
                  }
                  break;
               case PARENT:
                  curr = curr.parent;
                  if(verbose)
                  {
                     trace("\tparent",curr);
                  }
                  break;
               case PARENT_N:
                  levels = int(code.readUnsignedByte());
                  while(levels--)
                  {
                     curr = curr.parent;
                  }
                  if(verbose)
                  {
                     trace("\tparent_n",curr);
                  }
                  break;
               case CALL:
                  e = int(code.readUnsignedByte());
                  if(verbose)
                  {
                     trace("\tcall",e,curr.globals[e]);
                  }
                  func = curr.globals[e] as FLSLScope;
                  if(!func)
                  {
                     error(curr,"Can not find reference to reference " + e + ".");
                  }
                  i = int(func.paramCount - 1);
                  while(i >= 0)
                  {
                     func.locals[i] = stack.pop();
                     i--;
                  }
                  execute(func,out);
                  curr = scope;
                  break;
               case PROP:
                  prop = code.readUTF();
                  if(verbose)
                  {
                     trace("\tprop",prop);
                  }
                  if(!isNaN(Number(prop)))
                  {
                     stack.push(getNewRegisterOffset(stack.pop(),int(prop)));
                  }
                  else
                  {
                     stack.push(getNewRegisterFromMask(stack.pop(),strToMask(prop),prop.length));
                  }
                  break;
               case INDEX:
                  src1 = stack.pop();
                  src0 = stack.pop();
                  if(Boolean(isConstant(src0)) && Boolean(isConstant(src1)))
                  {
                     val = getRegisterValue(src1,0);
                     addr = getSourceAddress(src0 & 0xFFFF) + val;
                     reg = uint(src0 & 0xFFFF0000 | addr);
                     stack.push(reg);
                  }
                  else
                  {
                     stack.push(setRegisterIndirectValue(src0,src1));
                  }
                  break;
               case META:
                  dest = stack.pop();
                  propName = code.readUTF();
                  propvalue = code.readUTF();
                  global = globals[dest & 0xFFFF];
                  global[propName] = propvalue;
                  break;
               case IF:
                  jumpTo = code.readShort();
                  dest = stack.pop();
                  if(verbose)
                  {
                     trace("if",registerToStr(dest),toBoolean(dest));
                  }
                  param = globals[dest & 0xFFFF] as FLSLParam;
                  if(Boolean(param) && !param.value)
                  {
                     param.value = getSourceValues(dest & 0xFFFF);
                  }
                  if(!toBoolean(dest))
                  {
                     code.position = jumpTo;
                  }
                  break;
               case JUMP:
                  code.position = code.readShort();
                  break;
               case NOT:
                  src0 = stack.pop();
                  dest = alloc("not:" + names[src0 & 0xFFFF],CONST << 16);
                  out.push(id,dest,src0,0);
                  eval(id,dest,src0,src1);
                  stack.push(dest);
                  break;
               case OR:
                  src1 = stack.pop();
                  src0 = stack.pop();
                  if(toBoolean(src0))
                  {
                     stack.push(src0);
                  }
                  else if(toBoolean(src1))
                  {
                     stack.push(src1);
                  }
                  else
                  {
                     stack.push(alloc("null",CONST << 16));
                  }
                  break;
               case AND:
               case SEQ:
               case SNE:
               case SGE:
               case SLT:
                  src1 = stack.pop();
                  src0 = stack.pop();
                  dest = alloc("[" + names[src0 & 0xFFFF] + ":" + names[src1 & 0xFFFF] + "]",CONST << 16);
                  out.push(id,dest,src0,src1);
                  param = globals[src0 & 0xFFFF] as FLSLParam;
                  if(Boolean(param) && !param.value)
                  {
                     param.value = getSourceValues(src0 & 0xFFFF);
                  }
                  param = globals[src1 & 0xFFFF] as FLSLParam;
                  if(Boolean(param) && !param.value)
                  {
                     param.value = getSourceValues(src1 & 0xFFFF);
                  }
                  eval(id,dest,src0,src1);
                  stack.push(dest);
                  break;
               case DEBUG:
                  debugCount = int(code.readUnsignedByte());
                  debugData = "";
                  while(debugCount-- > 0)
                  {
                     src0 = stack.pop();
                     regSize = getRegisterSize(src0);
                     regType = getRegisterType(src0);
                     if(regType == STRING)
                     {
                        res = names[src0 & 0xFFFF];
                     }
                     else
                     {
                        regValues = [];
                        for(s = 0; s < regSize; s++)
                        {
                           regValues[s] = getRegisterValue(src0,s);
                        }
                        res = regValues.toString();
                     }
                     debugData = res + " " + debugData;
                  }
                  trace(debugData);
                  break;
               case DEBUG_D:
                  lastLine = code.readUnsignedShort();
                  lastPos = code.readUnsignedShort();
                  break;
               case DUP:
                  stack.push(stack[stack.length - 1]);
                  break;
               case SWAP:
                  src0 = stack.pop();
                  src1 = stack.pop();
                  stack.push(src0,src1);
                  break;
               case AGAL:
                  agal = int(code.readUnsignedByte());
                  count = int(code.readUnsignedByte());
                  if(verbose)
                  {
                     trace("\tagal","0x" + agal.toString(16),count);
                  }
                  if(count > 2)
                  {
                     src1 = stack.pop();
                  }
                  else
                  {
                     src1 = 0;
                  }
                  if(count > 1)
                  {
                     src0 = stack.pop();
                  }
                  else
                  {
                     src0 = 0;
                  }
                  if(count > 0)
                  {
                     dest = stack.pop();
                  }
                  else
                  {
                     dest = 0;
                  }
                  if(Boolean(isConstant(src0)) && Boolean(isConstant(src1)))
                  {
                     temp = src0;
                     src0 = createFrom(src0,src1);
                     out.push(OP_MOV,src0,temp,0);
                     eval(OP_MOV,src0,temp,0);
                  }
                  out.push(agal,dest,src0,src1);
                  eval(agal,dest,src0,src1);
                  break;
               case OP_MOV:
                  if(verbose)
                  {
                     trace("\tmov");
                  }
                  src0 = stack.pop();
                  dest = stack.pop();
                  if(src0)
                  {
                     out.push(id,dest,src0,0);
                     eval(id,dest,src0,0);
                     if(getRegisterType(dest) == OUTPUT)
                     {
                        if(names[dest & 0xFFFF] == Context3DProgramType.VERTEX)
                        {
                           outputVertex = src0;
                        }
                        if(names[dest & 0xFFFF] == Context3DProgramType.FRAGMENT)
                        {
                           outputFragment = src0;
                        }
                     }
                  }
                  else
                  {
                     states[getSourceAddress(dest & 0xFFFF)] = STATE_UNDEFINED;
                  }
                  break;
               case OP_NEG:
                  src0 = stack.pop();
                  if(isConstant(src0))
                  {
                     temp = src0;
                     src0 = createFrom(temp,temp);
                     out.push(OP_MOV,src0,temp,0);
                     eval(OP_MOV,src0,temp,0);
                  }
                  dest = alloc("neg:" + names[src0 & 0xFFFF],TEMPORAL << 16 | (src0 >> 24 & 3) << 22);
                  out.push(id,dest,src0,0);
                  eval(id,dest,src0,0);
                  stack.push(dest);
                  break;
               case RET:
                  return Boolean(stack.length) && scope.varType != VOID ? stack[stack.length - 1] : 0;
               default:
                  src1 = stack.pop();
                  src0 = stack.pop();
                  if(Boolean(isConstant(src0)) && Boolean(isConstant(src1)))
                  {
                     temp = src0;
                     src0 = createFrom(src0,src1);
                     out.push(OP_MOV,src0,temp,0);
                     eval(OP_MOV,src0,temp,0);
                  }
                  dest = createFrom(src0,src1);
                  stack.push(dest);
                  out.push(id,dest,src0,src1);
                  eval(id,dest,src0,src1);
            }
         }
         return Boolean(stack.length) && scope.varType != VOID ? stack[stack.length - 1] : 0;
      }
      
      private static function error(ns:FLSLScope, msg:String) : void
      {
         var s:FLSLScope = null;
         var n:String = ns ? ns.name : "null";
         var m:String = "";
         for each(s in stackCalls)
         {
            m = "    " + s.toString() + "\n" + m;
         }
         m = msg + "\n" + m;
         if(lastLine != -1)
         {
            throw new FLSLError(n + " - " + m.substr(0,-1),lastLine,lastPos);
         }
         throw n + " - " + m.substr(0,-1);
      }
      
      public static function createFrom(reg0:uint, reg1:uint, type:int = 1) : uint
      {
         var name:String = "temp";
         var size0:int = reg0 >> 24 & 3;
         var size1:int = reg1 >> 24 & 3;
         var size:int = size0 > size1 ? size0 : size1;
         return alloc(name,type << 16 | size << 22);
      }
      
      public static function getNewRegisterOffset(register:uint, offset:int) : uint
      {
         var index:int = (register & 0xFFFF) + offset;
         var mask:int = getRegisterMask(register);
         var size:int = getRegisterSize(register);
         var indirect:int = getRegisterIndirectValue(register);
         return index | mask << 16 | size - 1 << 24 | indirect << 26;
      }
      
      public static function getNewRegisterFromMask(register:uint, mask:int, maskSize:int) : uint
      {
         var component:int = 0;
         var regMask:int = register >> 16 & 0xFF;
         var regSize:int = register >> 24 & 3;
         var regType:int = getRegisterType(register);
         if(regType == INPUT)
         {
            regSize = 3;
         }
         var resultMask:int = 0;
         for(var i:int = 0; i < maskSize; i++)
         {
            component = mask >> (i << 1) & 3;
            resultMask |= (regMask >> (component << 1) & 3) << (i << 1);
            if(component > regSize)
            {
               throw "Mask is out of range in " + registerToStr(register) + ".";
            }
         }
         while(i < 4)
         {
            resultMask |= (regMask >> (i << 1) & 3) << (i << 1);
            i++;
         }
         var srcIndex:int = register & 0xFFFF;
         var indirect:int = register >> 26 & 0x3F;
         return srcIndex | resultMask << 16 | maskSize - 1 << 24 | indirect << 26;
      }
      
      public static function toBoolean(register:uint) : Boolean
      {
         var init:int = states[getSourceAddress(register & 0xFFFF)];
         if(init == STATE_UNDEFINED)
         {
            return false;
         }
         if(isFloat(register))
         {
            if((sources[register & 0xFFFF] >> 22 & 3) == 0)
            {
               return Boolean(getRegisterValue(register,0));
            }
         }
         return true;
      }
      
      public static function isFloat(register:uint) : int
      {
         if(register == 0)
         {
            return 0;
         }
         var type:int = sources[register & 0xFFFF] >> 16 & 0x3F;
         return type >= TEMPORAL && type <= MATRIX || type >= INPUT && type <= OUTPUT ? type : 0;
      }
      
      public static function isConstant(register:uint) : int
      {
         if(register == 0)
         {
            return 0;
         }
         var type:int = sources[register & 0xFFFF] >> 16 & 0x3F;
         return type == PARAM || type == CONST || type == MATRIX ? type : 0;
      }
      
      public static function isTemporal(register:uint) : int
      {
         if(register == 0)
         {
            return 0;
         }
         var type:int = sources[register & 0xFFFF] >> 16 & 0x3F;
         return type == TEMPORAL ? type : 0;
      }
      
      public static function getRegisterDataOffset(register:uint) : int
      {
         var src:uint = sources[register & 0xFFFF];
         var index:int = src & 0xFFFF;
         var size:int = (src >> 22 & 3) + 1;
         var offset:int = src >> 24 & 0xFF;
         return index + offset * size;
      }
      
      public static function getRegisterValue(register:uint, i:int) : Number
      {
         var src:uint = sources[register & 0xFFFF];
         var index:int = src & 0xFFFF;
         var size:int = (src >> 22 & 3) + 1;
         var offset:int = src >> 24 & 0xFF;
         var mask:int = register >> 16 & 0xFF;
         if(i >= size)
         {
            i = size - 1;
         }
         var pos:int = offset * size + (mask >> (i << 1) & 3);
         return float[index + pos];
      }
      
      public static function setRegisterValue(register:uint, i:int, value:Number) : void
      {
         if(states[register & 0xFFFF] & STATE_USER_DEFINED)
         {
            return;
         }
         var src:uint = sources[register & 0xFFFF];
         var index:int = src & 0xFFFF;
         var size:int = (src >> 22 & 3) + 1;
         var offset:int = src >> 24 & 0xFF;
         var mask:int = register >> 16 & 0xFF;
         var pos:int = offset * size + (mask >> (i << 1) & 3);
         float[index + pos] = value;
      }
      
      public static function getRegisterKind(register:uint) : int
      {
         var type:int = getRegisterType(register);
         switch(type)
         {
            case TEMPORAL:
               return R_TEMPORAL;
            case INPUT:
               return R_INPUT;
            case INTERPOLATED:
               return R_INTERPOLATED;
            case PARAM:
            case MATRIX:
            case CONST:
               return R_CONSTANT;
            case SAMPLER2D:
            case SAMPLERCUBE:
               return R_SAMPLER;
            case OUTPUT:
               if(names[register & 0xFFFF] == "depth")
               {
                  return R_DEPTH;
               }
               return R_OUTPUT;
            default:
               return -1;
         }
      }
      
      public static function getRegisterType(register:uint) : int
      {
         return sources[register & 0xFFFF] >> 16 & 0x3F;
      }
      
      public static function getRegisterMask(register:uint) : int
      {
         return register >> 16 & 0xFF;
      }
      
      public static function getRegisterSize(register:uint) : int
      {
         return (register >> 24 & 3) + 1;
      }
      
      public static function getRegisterIndirectValue(register:uint) : int
      {
         return register >> 26 & 0x3F;
      }
      
      public static function setRegisterIndirectValue(register:uint, indirectReg:uint) : uint
      {
         indirect[indirectCount] = indirectReg;
         register &= 0xFFFFFF | 3 << 24;
         register |= indirectCount << 26;
         var _loc4_:int = int(indirectCount + 1);
         indirectCount = _loc4_;
         return register;
      }
      
      public static function getSourceType(index:int) : int
      {
         return sources[index] >> 16 & 0x3F;
      }
      
      public static function getSourceOffset(index:int) : int
      {
         return sources[index] >> 24 & 0xFF;
      }
      
      public static function getSourceAddress(index:int) : int
      {
         var idx:int = sources[index] & 0xFFFFFF;
         var lst:int = index;
         while(index > 0)
         {
            if((sources[index] & 0xFFFFFF) != idx)
            {
               break;
            }
            lst = index;
            index--;
         }
         return lst;
      }
      
      public static function getSourceSize(index:int) : int
      {
         return (sources[index] >> 22 & 3) + 1;
      }
      
      public static function getSourceLength(i:int) : int
      {
         var index:* = getSourceAddress(i);
         var count:int = 1;
         var idx:int = sources[index] & 0xFFFFFF;
         index++;
         while(index < sources.length)
         {
            if((sources[index++] & 0xFFFFFF) != idx)
            {
               break;
            }
            count++;
         }
         return count;
      }
      
      public static function getSourceValues(index:int) : Vector.<Number>
      {
         index = getSourceAddress(index);
         var size:int = getSourceSize(index);
         var len:int = getSourceLength(index);
         var start:int = sources[index] & 0xFFFF;
         return float.slice(start,start + size * len);
      }
      
      public static function gc() : void
      {
         sources.length = 1;
         globals.length = 1;
         names.length = 1;
         states.length = 1;
         float.length = 1;
         stackCalls = null;
         stack = null;
         calls = null;
         outputVertex = 0;
         outputFragment = 0;
         srcCount = 1;
         floatCount = 1;
         indirectCount = 1;
         FLSLScope.resultOps = null;
      }
      
      public static function eval(op:int, dest:uint, reg0:uint, reg1:uint) : void
      {
         var i:int = 0;
         var result:Boolean = false;
         var size0:int = 0;
         var size1:int = 0;
         var length:Number = NaN;
         var size:int = (dest >> 24 & 3) + 1;
         states[getSourceAddress(dest & 0xFFFF)] = states[getSourceAddress(dest & 0xFFFF)] | STATE_INIT;
         if(!isFloat(dest))
         {
            return;
         }
         if(!isFloat(reg0))
         {
            return;
         }
         if(op == OP_KILL)
         {
            return;
         }
         if(op == SEQ || op == SNE || op == SGE || op == SLT)
         {
            result = op == SNE ? false : true;
            size0 = reg0 >> 24 & 3;
            size1 = reg1 >> 24 & 3;
            size = (size0 > size1 ? size0 : size1) + 1;
            for(i = 0; i < size; i++)
            {
               switch(op)
               {
                  case SEQ:
                     result &&= getRegisterValue(reg0,i) == getRegisterValue(reg1,i);
                     break;
                  case SNE:
                     result ||= getRegisterValue(reg0,i) != getRegisterValue(reg1,i);
                     break;
                  case SGE:
                     result &&= getRegisterValue(reg0,i) >= getRegisterValue(reg1,i);
                     break;
                  case SLT:
                     result &&= getRegisterValue(reg0,i) < getRegisterValue(reg1,i);
               }
            }
            setRegisterValue(dest,0,result ? 1 : 0);
            return;
         }
         i = 0;
         loop0:
         while(true)
         {
            if(i >= size)
            {
               if(op == OP_NRM)
               {
                  length = Math.sqrt(evalValues[0] * evalValues[0] + evalValues[1] * evalValues[1] + evalValues[2] * evalValues[2]);
                  evalValues[0] /= length;
                  evalValues[1] /= length;
                  evalValues[2] /= length;
               }
               i = 0;
               while(i < size)
               {
                  setRegisterValue(dest,i,evalValues[i]);
                  i++;
               }
               return;
            }
            switch(op)
            {
               case OP_MOV:
                  evalValues[i] = getRegisterValue(reg0,i);
                  break;
               case OP_ADD:
                  evalValues[i] = getRegisterValue(reg0,i) + getRegisterValue(reg1,i);
                  break;
               case OP_SUB:
                  evalValues[i] = getRegisterValue(reg0,i) - getRegisterValue(reg1,i);
                  break;
               case OP_MUL:
                  evalValues[i] = getRegisterValue(reg0,i) * getRegisterValue(reg1,i);
                  break;
               case OP_DIV:
                  evalValues[i] = getRegisterValue(reg0,i) / getRegisterValue(reg1,i);
                  break;
               case OP_NEG:
                  evalValues[i] = -getRegisterValue(reg0,i);
                  break;
               case OP_POW:
                  evalValues[i] = Math.pow(getRegisterValue(reg0,i),getRegisterValue(reg1,i));
                  break;
               case OP_MAX:
                  evalValues[i] = Math.max(getRegisterValue(reg0,i),getRegisterValue(reg1,i));
                  break;
               case OP_MIN:
                  evalValues[i] = Math.min(getRegisterValue(reg0,i),getRegisterValue(reg1,i));
                  break;
               case OP_SEQ:
                  evalValues[i] = getRegisterValue(reg0,i) == getRegisterValue(reg1,i) ? 1 : 0;
                  break;
               case OP_SNE:
                  evalValues[i] = getRegisterValue(reg0,i) != getRegisterValue(reg1,i) ? 1 : 0;
                  break;
               case OP_SGE:
                  evalValues[i] = getRegisterValue(reg0,i) >= getRegisterValue(reg1,i) ? 1 : 0;
                  break;
               case OP_SLT:
                  evalValues[i] = getRegisterValue(reg0,i) < getRegisterValue(reg1,i) ? 1 : 0;
                  break;
               case OP_NRM:
                  evalValues[i] = getRegisterValue(reg0,i);
                  break;
               case NOT:
                  evalValues[i] = Number(!toBoolean(reg0));
                  break;
               case AND:
                  evalValues[i] = Number(toBoolean(reg0) && toBoolean(reg1));
                  break;
               case OR:
                  evalValues[i] = Number(toBoolean(reg0) || toBoolean(reg1));
                  break loop0;
               default:
                  break loop0;
            }
            i++;
         }
      }
      
      public static function build() : FLSLProgram
      {
         var result:FLSLProgram = FLSLEngine.compile(FLSLScope.resultOps);
         FLSLScope.resultOps = null;
         FLSLEngine.gc();
         return result;
      }
      
      public static function compile(ops:Vector.<uint>) : FLSLProgram
      {
         var id:int = 0;
         var dest:int = 0;
         var src0:int = 0;
         var src1:int = 0;
         var name:String = null;
         var time:int = getTimer();
         filter(ops);
         var shared:Array = [];
         var fragment:Vector.<uint> = extractFragment(ops,shared);
         var vertex:Vector.<uint> = extractVertex(ops,shared);
         optimize(fragment);
         optimize(vertex);
         var debug:String = "";
         if(vertex.length == 0)
         {
            throw new FLSLError("Shader must write output vertex to be used as a static material.");
         }
         if(fragment.length == 0)
         {
            throw new FLSLError("Shader must write output fragment to be used as a static material.");
         }
         var prg:FLSLProgram = new FLSLProgram();
         prg.debug = debug;
         prg.vertexBytes = new ByteArray();
         prg.vertexBytes.endian = Endian.LITTLE_ENDIAN;
         prg.vertexBytes.writeByte(160);
         prg.vertexBytes.writeUnsignedInt(FLSL.agalVersion);
         prg.vertexBytes.writeByte(161);
         prg.vertexBytes.writeByte(0);
         prg.fragmentBytes = new ByteArray();
         prg.fragmentBytes.endian = Endian.LITTLE_ENDIAN;
         prg.fragmentBytes.writeByte(160);
         prg.fragmentBytes.writeUnsignedInt(FLSL.agalVersion);
         prg.fragmentBytes.writeByte(161);
         prg.fragmentBytes.writeByte(1);
         _registers[R_INPUT].reset("inputs",8);
         _registers[R_CONSTANT].reset("vertex constants",FLSL.agalVersion == 1 ? 128 : 250);
         _registers[R_TEMPORAL].reset("vertex temporals",FLSL.agalVersion == 1 ? 8 : 26);
         _registers[R_OUTPUT].reset("vertex outputs",1);
         _registers[R_INTERPOLATED].reset("interpolated",FLSL.agalVersion == 1 ? 8 : 10);
         _currBytes = prg.vertexBytes;
         _firstRead = [];
         _write = new Dictionary();
         _state = Context3DProgramType.VERTEX;
         allocRegisters(vertex,prg);
         if(vertex.length)
         {
            write(vertex,vertex.length - 1,[]);
         }
         _registers[R_CONSTANT].reset("fragment constants",FLSL.agalVersion == 1 ? 28 : 64);
         _registers[R_TEMPORAL].reset("fragment temporals",FLSL.agalVersion == 1 ? 8 : 26);
         _registers[R_SAMPLER].reset("samplers",FLSL.agalVersion == 1 ? 8 : 16);
         _registers[R_OUTPUT].reset("fragment outputs",FLSL.agalVersion == 1 ? 1 : 4);
         _registers[R_DEPTH].reset("depth",1);
         _currBytes = prg.fragmentBytes;
         _firstRead = [];
         _write = new Dictionary();
         _state = Context3DProgramType.FRAGMENT;
         allocRegisters(fragment,prg);
         if(fragment.length)
         {
            write(fragment,fragment.length - 1,[]);
         }
         while(prg.vertexConstants.length % 4)
         {
            prg.vertexConstants.push(0);
         }
         while(prg.fragmentConstants.length % 4)
         {
            prg.fragmentConstants.push(0);
         }
         _currBytes = null;
         _firstRead = null;
         _write = null;
         _registers[R_INPUT].dispose();
         _registers[R_CONSTANT].dispose();
         _registers[R_TEMPORAL].dispose();
         _registers[R_OUTPUT].dispose();
         _registers[R_INTERPOLATED].dispose();
         _registers[R_SAMPLER].dispose();
         for(var i:* = 0; i < ops.length; )
         {
            id = int(ops[i++]);
            dest = int(ops[i++]);
            src0 = int(ops[i++]);
            src1 = int(ops[i++]);
            name = names[dest & 0xFFFF];
            if(name == Context3DProgramType.VERTEX)
            {
               continue;
            }
            if(name == Context3DProgramType.FRAGMENT)
            {
               continue;
            }
            if(name == "depth")
            {
               continue;
            }
            if(!(id == OP_MOV && getRegisterKind(dest) == R_OUTPUT))
            {
               continue;
            }
            switch(typeof prg[name])
            {
               case "string":
                  prg[name] = names[src0 & 0xFFFF];
                  break;
               case "number":
                  prg[name] = getRegisterValue(src0,0);
                  break;
               case "boolean":
                  prg[name] = getRegisterValue(src0,0);
                  break;
               case "object":
                  switch(name)
                  {
                     case "scissor":
                        prg.scissor = new Rectangle();
                        prg.scissor.x = getRegisterValue(src0,0);
                        prg.scissor.y = getRegisterValue(src0,1);
                        prg.scissor.width = getRegisterValue(src0,2);
                        prg.scissor.height = getRegisterValue(src0,3);
                        break;
                     case "colorMask":
                        prg.colorMask = Vector.<Boolean>(getSourceValues(src0 & 0xFFFF));
                        break;
                     case "target":
                        prg.target = globals[src0 & 0xFFFF] as FLSLSampler;
                        break;
                     default:
                        throw "property \'" + name + "\' is not a valid program output.";
                  }
            }
         }
         _currBytes = null;
         time = getTimer() - time;
         return prg;
      }
      
      private static function filter(ops:Vector.<uint>) : void
      {
         var vertex:Boolean = false;
         var i:int = 0;
         var id:uint = 0;
         var dest:uint = 0;
         var src0:uint = 0;
         var src1:uint = 0;
         var frgIndex:int = 0;
         var type:int = 0;
         var read:Array = null;
         var pass:Boolean = false;
         var write:Array = null;
         var fragment:Array = [];
         for(i = ops.length - 4; i >= 4; i -= 4)
         {
            dest = ops[i + 1];
            if(getRegisterType(dest) == OUTPUT)
            {
               if(names[dest & 0xFFFF] == "vertex")
               {
                  if(!vertex)
                  {
                     vertex = true;
                  }
                  else
                  {
                     ops.splice(i,4);
                  }
               }
               if(names[dest & 0xFFFF] == "fragment")
               {
                  frgIndex = (dest & 0xFFFF) - getSourceAddress(dest & 0xFFFF);
                  if(!fragment[frgIndex])
                  {
                     fragment[frgIndex] = true;
                  }
                  else
                  {
                     ops.splice(i,4);
                  }
               }
            }
         }
         do
         {
            read = [];
            pass = true;
            for(i = 0; i < ops.length; i += 4)
            {
               id = ops[i];
               src0 = ops[i + 2];
               src1 = ops[i + 3];
               if(src0)
               {
                  read[getSourceAddress(src0 & 0xFFFF)] = true;
               }
               if(src1)
               {
                  read[getSourceAddress(src1 & 0xFFFF)] = true;
               }
               if(src0 >> 26)
               {
                  read[getSourceAddress(indirect[src0 >> 26] & 0xFFFF)] = true;
               }
               if(src1 >> 26)
               {
                  read[getSourceAddress(indirect[src1 >> 26] & 0xFFFF)] = true;
               }
            }
            for(i = 0; i < ops.length; i += 4)
            {
               dest = ops[i + 1];
               if(dest)
               {
                  if(getRegisterType(dest) != OUTPUT)
                  {
                     if(read[getSourceAddress(dest & 0xFFFF)] != true)
                     {
                        ops.splice(i,4);
                        i -= 4;
                        pass = false;
                     }
                  }
               }
            }
            write = [];
            for(i = 0; i < ops.length; i += 4)
            {
               id = ops[i];
               dest = ops[i + 1];
               if(Boolean(write[dest & 0xFFFF]) && getRegisterSize(dest) == getSourceSize(dest & 0xFFFF))
               {
                  ops.splice(write[dest & 0xFFFF],4);
                  i -= 4;
                  pass = false;
                  break;
               }
               write[dest & 0xFFFF] = i;
               delete write[ops[i + 2] & 0xFFFF];
               delete write[ops[i + 3] & 0xFFFF];
            }
         }
         while(!pass);
      }
      
      public static function extractVertex(ops:Vector.<uint>, read:Array) : Vector.<uint>
      {
         var output:Boolean = false;
         var src1:uint = 0;
         var src0:uint = 0;
         var dest:uint = 0;
         var id:uint = 0;
         var destType:int = 0;
         var src0Type:int = 0;
         var src1Type:int = 0;
         var out:Vector.<uint> = new Vector.<uint>();
         var i:int = int(ops.length);
         while(i > 0)
         {
            src1 = ops[--i];
            src0 = ops[--i];
            dest = ops[--i];
            id = ops[--i];
            destType = getSourceType(dest & 0xFFFF);
            src0Type = getSourceType(src0 & 0xFFFF);
            src1Type = getSourceType(src1 & 0xFFFF);
            if(destType == OUTPUT)
            {
               if(!(!output && names[dest & 0xFFFF] == Context3DProgramType.VERTEX))
               {
                  continue;
               }
               read[getSourceAddress(dest & 0xFFFF)] = true;
               output = true;
            }
            if(!isConstant(dest))
            {
               if(id != OP_TEX)
               {
                  if(id != OP_TED)
                  {
                     if(id != OP_KILL)
                     {
                        if(read[getSourceAddress(dest & 0xFFFF)])
                        {
                           if(src0)
                           {
                              read[getSourceAddress(src0 & 0xFFFF)] = true;
                           }
                           if(src1)
                           {
                              read[getSourceAddress(src1 & 0xFFFF)] = true;
                           }
                           if(src0 >> 26)
                           {
                              read[getSourceAddress(indirect[src0 >> 26] & 0xFFFF)] = true;
                           }
                           if(src1 >> 26)
                           {
                              read[getSourceAddress(indirect[src1 >> 26] & 0xFFFF)] = true;
                           }
                           out.unshift(id,dest,src0,src1);
                        }
                     }
                  }
               }
            }
         }
         if(!output)
         {
            out.length = 0;
         }
         return out;
      }
      
      public static function extractFragment(ops:Vector.<uint>, shared:Array) : Vector.<uint>
      {
         var output:Boolean = false;
         var src1:uint = 0;
         var src0:uint = 0;
         var dest:uint = 0;
         var id:uint = 0;
         var destType:int = 0;
         var src0Type:int = 0;
         var src1Type:int = 0;
         var read:Array = [];
         var out:Vector.<uint> = new Vector.<uint>();
         var i:int = int(ops.length);
         while(i > 0)
         {
            src1 = ops[--i];
            src0 = ops[--i];
            dest = ops[--i];
            id = ops[--i];
            destType = getSourceType(dest & 0xFFFF);
            src0Type = getSourceType(src0 & 0xFFFF);
            src1Type = getSourceType(src1 & 0xFFFF);
            if(!isConstant(dest))
            {
               if(destType != INTERPOLATED)
               {
                  if(destType == OUTPUT)
                  {
                     if(names[dest & 0xFFFF] == "depth")
                     {
                        read[getSourceAddress(dest & 0xFFFF)] = true;
                     }
                     else
                     {
                        if(names[dest & 0xFFFF] != Context3DProgramType.FRAGMENT)
                        {
                           continue;
                        }
                        read[getSourceAddress(dest & 0xFFFF)] = true;
                        output = true;
                     }
                  }
                  if(Boolean(read[getSourceAddress(dest & 0xFFFF)]) || Boolean(id == OP_KILL) || isConditional(id))
                  {
                     if(src0Type == INPUT)
                     {
                        throw "Input \'" + registerToStr(src0) + "\' can not be read in fragment programs.";
                     }
                     if(src1Type == INPUT)
                     {
                        throw "Input \'" + registerToStr(src1) + "\' can not be read in fragment programs.";
                     }
                     if(src0)
                     {
                        read[getSourceAddress(src0 & 0xFFFF)] = true;
                     }
                     if(src1)
                     {
                        read[getSourceAddress(src1 & 0xFFFF)] = true;
                     }
                     if(getRegisterType(src0) == INTERPOLATED)
                     {
                        shared[getSourceAddress(src0 & 0xFFFF)] = true;
                     }
                     if(getRegisterType(src1) == INTERPOLATED)
                     {
                        shared[getSourceAddress(src1 & 0xFFFF)] = true;
                     }
                     if(src0 >> 26)
                     {
                        read[getSourceAddress(indirect[src0 >> 26] & 0xFFFF)] = true;
                     }
                     if(src1 >> 26)
                     {
                        read[getSourceAddress(indirect[src1 >> 26] & 0xFFFF)] = true;
                     }
                     out.unshift(id,dest,src0,src1);
                  }
               }
            }
         }
         if(!output)
         {
            out.length = 0;
         }
         return out;
      }
      
      private static function pushRegister(reg:uint, type:int) : uint
      {
         var source:uint = uint(0 | type << 16 | 3 << 22 | 1 << 24);
         return FLSLEngine.alloc("new:" + names[reg & 0xFFFF],source);
      }
      
      private static function canBeOptimized(register:uint) : int
      {
         var type:int = getRegisterType(register);
         if(type == 0)
         {
            return 0;
         }
         if(type != INTERPOLATED && type != SAMPLER2D && type != SAMPLERCUBE)
         {
            return type;
         }
         return 0;
      }
      
      private static function compareMasks(r0:uint, r1:uint) : Boolean
      {
         if(r0 == r1)
         {
            return true;
         }
         return false;
      }
      
      private static function bothAreConstants(r0:uint, r1:uint) : Boolean
      {
         if(r0 == 0 || r1 == 0)
         {
            return true;
         }
         return isConstant(r0) != 0 && isConstant(r1) != 0;
      }
      
      private static function isConditional(id:uint) : Boolean
      {
         if(id == OP_IFE)
         {
            return true;
         }
         if(id == OP_INE)
         {
            return true;
         }
         if(id == OP_IFG)
         {
            return true;
         }
         if(id == OP_ILT)
         {
            return true;
         }
         if(id == OP_ELS)
         {
            return true;
         }
         if(id == OP_EIF)
         {
            return true;
         }
         return false;
      }
      
      public static function optimize(ops:Vector.<uint>) : void
      {
         var i:int = 0;
         var e:int = 0;
         var id:uint = 0;
         var dest:uint = 0;
         var src0:uint = 0;
         var src1:uint = 0;
         var pass:Boolean = false;
         var required:Boolean = false;
         var read:Array = [];
         for(i = ops.length - 4; i >= 0; i -= 4)
         {
            id = ops[i];
            dest = ops[i + 1];
            src0 = ops[i + 2];
            src1 = ops[i + 3];
            pass = true;
            if(id == OP_MOV && Boolean(canBeOptimized(dest)))
            {
               if(!read[getSourceAddress(src0 & 0xFFFF)])
               {
                  for(e = i - 4; e >= 0; e -= 4)
                  {
                     if(ops[e] == OP_KILL)
                     {
                        break;
                     }
                     if(isConditional(ops[e]))
                     {
                        break;
                     }
                     if((src0 & 0xFFFF) == (ops[e + 2] & 0xFFFF))
                     {
                        break;
                     }
                     if((src0 & 0xFFFF) == (ops[e + 3] & 0xFFFF))
                     {
                        break;
                     }
                     if(compareMasks(ops[e + 1],src0))
                     {
                        ops[e + 1] = dest;
                        ops.splice(i,4);
                        pass = false;
                        break;
                     }
                  }
               }
               if(pass)
               {
                  required = false;
                  for(e = i + 4; e < ops.length; e += 4)
                  {
                     if((dest & 0xFFFF) == (ops[e + 1] & 0xFFFF))
                     {
                        break;
                     }
                     if(compareMasks(dest,ops[e + 2]))
                     {
                        if(bothAreConstants(src0,ops[e + 3]))
                        {
                           required = true;
                        }
                        else
                        {
                           ops[e + 2] = src0;
                           pass = false;
                        }
                     }
                     if(compareMasks(dest,ops[e + 3]))
                     {
                        if(bothAreConstants(src0,ops[e + 2]))
                        {
                           required = true;
                        }
                        else
                        {
                           ops[e + 3] = src0;
                           pass = false;
                        }
                     }
                     if((dest & 0xFFFF) == (ops[e + 2] & 0xFFFF))
                     {
                        required = true;
                     }
                     if((dest & 0xFFFF) == (ops[e + 3] & 0xFFFF))
                     {
                        required = true;
                     }
                  }
                  if(!pass && !required)
                  {
                     ops.splice(i,4);
                  }
               }
            }
            read[getSourceAddress(src0 & 0xFFFF)] = true;
            read[getSourceAddress(src1 & 0xFFFF)] = true;
            if(src0 >> 26)
            {
               read[getSourceAddress(indirect[src0 >> 26] & 0xFFFF)] = true;
            }
            if(src1 >> 26)
            {
               read[getSourceAddress(indirect[src1 >> 26] & 0xFFFF)] = true;
            }
         }
         for(i = 0; i < ops.length; i += 4)
         {
            id = ops[i];
            dest = ops[i + 1];
            src0 = ops[i + 2];
            src1 = ops[i + 3];
            pass = true;
            if(!(Boolean(getRegisterIndirectValue(src0)) || Boolean(getRegisterIndirectValue(src1))))
            {
               if(Boolean(id == OP_MOV && canBeOptimized(dest) && isConstant(src0)) && Boolean(getRegisterMask(dest) == FULL) && getRegisterSize(dest) == 4)
               {
                  for(e = i + 4; e < ops.length; e += 4)
                  {
                     if((dest & 0xFFFF) == (ops[e + 1] & 0xFFFF))
                     {
                        if(ops[e] != OP_MOV || (src0 & 0xFFFF) != (ops[e + 2] & 0xFFFF))
                        {
                           pass = false;
                        }
                     }
                  }
                  if(pass)
                  {
                     for(e = i + 4; e < ops.length; e += 4)
                     {
                        if(!bothAreConstants(src0,ops[e + 3]) && (dest & 0xFFFF) == (ops[e + 2] & 0xFFFF))
                        {
                           ops[e + 2] = (ops[e + 2] & 0xFFFF0000) + (src0 & 0xFFFF);
                        }
                        else
                        {
                           pass == false;
                        }
                        if(!bothAreConstants(src0,ops[e + 2]) && (dest & 0xFFFF) == (ops[e + 3] & 0xFFFF))
                        {
                           ops[e + 3] = (ops[e + 3] & 0xFFFF0000) + (src0 & 0xFFFF);
                        }
                        else
                        {
                           pass = false;
                        }
                     }
                     if(pass && getRegisterType(dest) != OUTPUT)
                     {
                        ops.splice(i,4);
                        i -= 4;
                     }
                  }
               }
            }
         }
      }
      
      private static function allocRegisters(ops:Vector.<uint>, prg:FLSLProgram) : void
      {
         var i:int = 0;
         var len:int = int(ops.length);
         for(i = 0; i < len; i += 4)
         {
            if(getRegisterType(ops[i + 2]) == CONST)
            {
               allocProgramRegister(ops[i + 2],prg);
            }
            if(getRegisterType(ops[i + 3]) == CONST)
            {
               allocProgramRegister(ops[i + 3],prg);
            }
         }
         var constants:FLSLRegister = _registers[R_CONSTANT];
         for(i = 0; i < constants.memory.length; i++)
         {
            if(constants.memory[i] != 0)
            {
               constants.memory[i] = 15;
            }
         }
         for(i = 0; i < len; i += 4)
         {
            if(getRegisterType(ops[i + 1]) != TEMPORAL)
            {
               allocProgramRegister(ops[i + 1],prg);
            }
            if(getRegisterType(ops[i + 2]) != TEMPORAL)
            {
               allocProgramRegister(ops[i + 2],prg);
            }
            if(getRegisterType(ops[i + 3]) != TEMPORAL)
            {
               allocProgramRegister(ops[i + 3],prg);
            }
         }
      }
      
      private static function allocProgramRegister(register:uint, prg:FLSLProgram) : void
      {
         var i:int = 0;
         var e:int = 0;
         var index:int = 0;
         var input:FLSLInput = null;
         var target:Vector.<Number> = null;
         var values:Vector.<Number> = null;
         var address:int = 0;
         var param:FLSLParam = null;
         var matrix:FLSLMatrix = null;
         var sampler:FLSLSampler = null;
         index = register & 0xFFFF;
         var kind:int = getRegisterKind(register);
         if(kind == -1)
         {
            return;
         }
         var type:int = getRegisterType(register);
         var reg:FLSLRegister = _registers[kind];
         var size:int = getSourceSize(index);
         var length:int = getSourceLength(index);
         if(reg.alloc(register) == -1)
         {
            return;
         }
         if(register >> 26)
         {
            allocProgramRegister(indirect[register >> 26],prg);
         }
         switch(type)
         {
            case TEMPORAL:
            case OUTPUT:
            case INTERPOLATED:
               break;
            case INPUT:
               input = globals[index] as FLSLInput;
               prg.inputs.push(input);
               break;
            case CONST:
               target = _state == Context3DProgramType.VERTEX ? prg.vertexConstants : prg.fragmentConstants;
               values = getSourceValues(index);
               address = int(_registers[R_CONSTANT].addr[getSourceAddress(index)]);
               if(target.length < address + values.length)
               {
                  target.length = address + values.length;
               }
               i = 0;
               while(i < values.length)
               {
                  target[i + address] = values[i];
                  i++;
               }
               break;
            case PARAM:
               param = globals[index] as FLSLParam;
               param.format = "float" + size;
               param.length = length;
               if(param.semantic == "")
               {
                  if(!param.value || (states[register & 0xFFFF] & STATE_USER_DEFINED) == 0)
                  {
                     param.value = getSourceValues(index);
                  }
                  i = size;
                  while(param.value.length < 4 * length)
                  {
                     e = 0;
                     while(e < 4 - size)
                     {
                        param.value.splice(i + e,0,1);
                        e++;
                     }
                     i += 4;
                  }
               }
               prg.params.push(param);
               prg.pTarget.push(_state);
               prg.pOffset.push(getAddress(register));
               break;
            case MATRIX:
               matrix = globals[index] as FLSLMatrix;
               if(!matrix.semantic)
               {
                  matrix.value = matrix.value || new Matrix3D(getSourceValues(index));
               }
               prg.matrix.push(matrix);
               prg.mTarget.push(_state);
               prg.mOffset.push(getAddress(register));
               break;
            case SAMPLER2D:
            case SAMPLERCUBE:
               sampler = globals[index] as FLSLSampler;
               prg.samplers.push(sampler);
         }
      }
      
      private static function getAddress(register:uint) : int
      {
         var type:int = getRegisterType(register);
         var reg:FLSLRegister = _registers[getRegisterKind(register)];
         return reg.addr[getSourceAddress(register & 0xFFFF)] / 4;
      }
      
      private static function getPointer(register:uint) : int
      {
         var type:int = getRegisterType(register);
         var kind:int = getRegisterKind(register);
         if(kind == -1)
         {
            return 0;
         }
         var reg:FLSLRegister = _registers[kind];
         var index:int = register & 0xFFFF;
         var size:int = getSourceSize(index);
         var offset:int = getSourceOffset(index);
         return reg.addr[getSourceAddress(index)] + offset * (size >= 3 ? 4 : size);
      }
      
      private static function getStringAddr(register:uint) : uint
      {
         return getRegisterKind(register) + (getPointer(register) / 4 << 16);
      }
      
      private static function write(ops:Vector.<uint>, i:int, read:Array) : void
      {
         var delDest:Boolean = false;
         var delSrc0:Boolean = false;
         var delSrc1:Boolean = false;
         var size:int = 0;
         var mask:int = 0;
         var src0Mask:int = 0;
         var src1Mask:int = 0;
         var src1:uint = ops[i--];
         var src0:uint = ops[i--];
         var dest:uint = ops[i--];
         var id:uint = ops[i--];
         if(Boolean(dest) && !read[getSourceAddress(dest & 0xFFFF)])
         {
            delDest = true;
            read[getSourceAddress(dest & 0xFFFF)] = true;
         }
         if(Boolean(src0) && !read[getSourceAddress(src0 & 0xFFFF)])
         {
            delSrc0 = true;
            read[getSourceAddress(src0 & 0xFFFF)] = true;
         }
         if(Boolean(src1) && !read[getSourceAddress(src1 & 0xFFFF)])
         {
            delSrc1 = true;
            read[getSourceAddress(src1 & 0xFFFF)] = true;
         }
         if(i > 0)
         {
            write(ops,i,read);
         }
         if(isTemporal(dest))
         {
            allocProgramRegister(dest,null);
         }
         if(isTemporal(src0))
         {
            allocProgramRegister(src0,null);
         }
         if(isTemporal(src1))
         {
            allocProgramRegister(src1,null);
         }
         if(isFloat(dest))
         {
            size = getRegisterSize(dest);
            mask = getRegisterMask(dest) + getPointer(dest) % 4 * UP;
         }
         var flags:uint = 0;
         switch(id)
         {
            case OP_M33:
            case OP_M34:
            case OP_NRM:
            case OP_CROSS:
               flags |= F_MASK3;
               break;
            case OP_DP3:
            case OP_DP4:
            case OP_SGE:
            case OP_SLT:
            case OP_SEQ:
            case OP_SNE:
               flags |= F_MASK1;
         }
         var addr:uint = getStringAddr(dest);
         if(Boolean(isFloat(dest)) && !_firstRead[addr])
         {
            if(flags & F_MASK3)
            {
               _currBytes.writeUnsignedInt(OP_MOV);
               writeDest(228,4,dest);
               _currBytes.writeShort(0);
               _currBytes.writeByte(0);
               _currBytes.writeByte(228);
               _currBytes.writeUnsignedInt(1);
               _currBytes.writeUnsignedInt(0);
               _currBytes.writeUnsignedInt(0);
            }
            else
            {
               mask = FULL;
               size = 4;
            }
            _firstRead[addr] = true;
         }
         if(isFloat(src0))
         {
            src0Mask = swizzle(mask,size,src0,flags);
         }
         if(isFloat(src1))
         {
            src1Mask = swizzle(mask,size,src1,flags);
         }
         if(flags & F_MASK3)
         {
            mask = M_XYZ;
            size = 3;
         }
         if(id == OP_M33 || id == OP_M34 || id == OP_M44)
         {
            src1Mask = FULL;
         }
         _currBytes.writeUnsignedInt(id);
         writeDest(mask,size,dest);
         writeSource(src0,src0Mask);
         writeSource(src1,src1Mask);
         if(delDest)
         {
            _registers[R_TEMPORAL].free(dest);
         }
         if(delSrc0)
         {
            _registers[R_TEMPORAL].free(src0);
         }
         if(delSrc1)
         {
            _registers[R_TEMPORAL].free(src1);
         }
      }
      
      private static function swizzle(destMask:int, destSize:int, src:uint, flags:int) : int
      {
         var srcMask:int = 0;
         var i:int = 0;
         var d:int = 0;
         var s:int = 0;
         var f:int = 0;
         var result:int = 0;
         var size:int = getRegisterSize(src);
         var mask:int = getRegisterMask(src);
         var type:int = getRegisterType(src);
         if(size > 1)
         {
            result = mask & 255 >> 8 - size * 2;
         }
         else
         {
            result = (mask & 3) * UP;
         }
         if((flags & (F_MASK1 | F_MASK3)) == 0)
         {
            srcMask = result;
            result = 0;
            for(i = 0; i < destSize; i++)
            {
               d = destMask >> (i << 1) & 3;
               s = srcMask >> (i << 1) & 3;
               f = s << (d << 1);
               result |= f;
            }
            while(i < 4)
            {
               result |= f << i * 2;
               i++;
            }
         }
         result += getPointer(src) % 4 * UP & 0xFF;
         if(type != TEMPORAL || _write[getStringAddr(src)] == 15)
         {
            if(Boolean(destMask & M_XYZ) && Boolean(size == 3) && (result & MASK_XYZ) == M_XYZ)
            {
               result = FULL;
            }
            else if(Boolean(destMask & M_XY) && Boolean(size == 2) && (result & MASK_XY) == M_XY)
            {
               result = FULL;
            }
            else if(Boolean(destMask & M_X) && Boolean(size == 1) && (result & MASK_X) == M_X)
            {
               result = FULL;
            }
         }
         return result;
      }
      
      private static function writeDest(mask:int, size:int, dest:uint) : void
      {
         var w:int = 0;
         var i:int = 0;
         var x:int = 0;
         if(dest)
         {
            if(dest >> 26)
            {
               throw "Destination " + names[dest & 0xFFFF] + " can not have indirect address.";
            }
            for(i = 0; i < size; i++)
            {
               x = 1 << (mask >> (i << 1) & 3);
               if(w & x)
               {
                  throw "Invalid write mask \'" + maskToStr(getRegisterMask(dest),getRegisterSize(dest)) + "\'. Components can not be repeteated.";
               }
               w |= x;
            }
            if(getRegisterKind(dest) == R_DEPTH)
            {
               w = 1;
            }
            if(isTemporal(dest))
            {
               _write[getSourceAddress(dest & 0xFFFF)] = _write[getSourceAddress(dest & 0xFFFF)] | w;
            }
            _write[getStringAddr(dest)] = _write[getStringAddr(dest)] | w;
            _currBytes.writeShort(getPointer(dest) / 4);
            _currBytes.writeByte(w);
            _currBytes.writeByte(getRegisterKind(dest));
         }
         else
         {
            _currBytes.writeShort(0);
            _currBytes.writeShort(0);
         }
      }
      
      private static function writeSource(src:uint, mask:int) : void
      {
         var addr:int = 0;
         var s:FLSLSampler = null;
         var flags:uint = 0;
         var indirectReg:uint = 0;
         if(getRegisterKind(src) == R_SAMPLER)
         {
            addr = getSourceAddress(src & 0xFFFF);
            s = globals[addr] as FLSLSampler;
            if(s.value)
            {
               s.type = s.value.typeMode;
               s.wrap = s.value.wrapMode;
               s.mip = s.value.mipMode;
               s.filter = s.value.filterMode;
               s.bias = s.value.bias;
               s.format = s.value.format;
               s.options = s.value.options;
            }
            if(s.type != 0)
            {
               s.wrap = 0;
            }
            if(s.format == 3)
            {
               s.format = 0;
            }
            if(s.format == 4)
            {
               s.format = 0;
            }
            flags = 5;
            flags |= s.format << SAMPLER_FORMAT_SHIFT;
            flags |= s.type << SAMPLER_TYPE_SHIFT;
            flags |= s.options << SAMPLER_SPECIAL_SHIFT;
            flags |= s.wrap << SAMPLER_WRAP_SHIFT;
            flags |= s.mip << SAMPLER_MIPMAP_SHIFT;
            flags |= s.filter << SAMPLER_FILTER_SHIFT;
            _currBytes.writeShort(getAddress(src));
            _currBytes.writeByte(s.bias);
            _currBytes.writeByte(0);
            _currBytes.writeUnsignedInt(flags);
         }
         else if(isFloat(src))
         {
            if(isTemporal(src))
            {
               if(!_write[getSourceAddress(src & 0xFFFF)])
               {
                  throw names[src & 0xFFFF] + " is read but never written." + FLSL.registerToStr(src);
               }
            }
            indirectReg = indirect[src >> 26];
            _currBytes.writeShort(indirectReg ? getAddress(indirectReg) : int(getPointer(src) / 4));
            _currBytes.writeByte(indirectReg ? int(getPointer(src) / 4) : 0);
            _currBytes.writeByte(mask);
            _currBytes.writeByte(getRegisterKind(src));
            _currBytes.writeByte(indirectReg ? getRegisterKind(indirectReg) : 0);
            _currBytes.writeByte(indirectReg ? getRegisterMask(indirectReg) & 3 : 0);
            _currBytes.writeByte(indirectReg ? INDIRECT : DIRECT);
         }
         else
         {
            _currBytes.writeUnsignedInt(0);
            _currBytes.writeUnsignedInt(0);
         }
      }
   }
}

