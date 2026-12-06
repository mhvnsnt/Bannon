package flare.flsl
{
   import flash.utils.*;
   
   public class FLSLDisassembler extends FLSL
   {
      
      private static var _state:int;
      
      private static var _vertexCount:int;
      
      private static var _fragmentCount:int;
      
      private static var _result:String;
      
      public function FLSLDisassembler()
      {
         super();
      }
      
      public static function print(vtx:ByteArray, frg:ByteArray) : String
      {
         _vertexCount = 0;
         _fragmentCount = 0;
         _result = "";
         _state = 0;
         vtx.position = 7;
         while(vtx.bytesAvailable > 0)
         {
            getOpCode(++_vertexCount,vtx.readUnsignedInt(),vtx);
         }
         _result += "-----------\n";
         _state = 1;
         frg.position = 7;
         while(frg.bytesAvailable > 0)
         {
            getOpCode(++_fragmentCount,frg.readUnsignedInt(),frg);
         }
         _result += "-----------\n";
         _result += "vertex: " + _vertexCount + " / fragment: " + _fragmentCount;
         return _result;
      }
      
      public static function printVertex(bytes:ByteArray) : String
      {
         _state = 0;
         _result = "";
         _vertexCount = 0;
         bytes.position = 7;
         while(bytes.bytesAvailable > 0)
         {
            getOpCode(++_vertexCount,bytes.readUnsignedInt(),bytes);
         }
         return _result;
      }
      
      public static function printFragment(bytes:ByteArray) : String
      {
         _state = 1;
         _result = "";
         _fragmentCount = 0;
         bytes.position = 7;
         while(bytes.bytesAvailable > 0)
         {
            getOpCode(++_fragmentCount,bytes.readUnsignedInt(),bytes);
         }
         return _result;
      }
      
      private static function getOpCode(count:int, id:int, bytes:ByteArray) : void
      {
         switch(id)
         {
            case OP_MOV:
            case OP_SAT:
            case OP_FRC:
            case OP_RCP:
            case OP_SQRT:
            case OP_RSQ:
            case OP_LOG:
            case OP_EXP:
            case OP_NRM:
            case OP_SIN:
            case OP_COS:
            case OP_ABS:
            case OP_NEG:
               _result += count + " " + OPS[id] + " " + getDest(bytes) + " " + getSource(bytes) + " " + getNull(bytes) + "\n";
               break;
            case OP_KILL:
               bytes.readUnsignedShort();
               bytes.readUnsignedByte();
               bytes.readUnsignedByte();
               _result += count + " " + OPS[id] + " " + getSource(bytes) + " " + getNull(bytes) + "\n";
               break;
            case OP_TEX:
            case OP_TED:
               _result += count + " " + OPS[id] + " " + getDest(bytes) + " " + getSource(bytes) + " " + getSampler(bytes) + "\n";
               break;
            default:
               _result += count + " " + OPS[id] + " " + getDest(bytes) + " " + getSource(bytes) + " " + getSource(bytes) + "\n";
         }
      }
      
      private static function getNull(bytes:ByteArray) : String
      {
         bytes.readUnsignedInt();
         bytes.readUnsignedInt();
         return "";
      }
      
      private static function getDest(bytes:ByteArray) : String
      {
         var index:int = int(bytes.readUnsignedShort());
         var dmask:int = int(bytes.readUnsignedByte());
         var data:int = int(bytes.readUnsignedByte());
         var dsmask:String = "";
         if(dmask & 1)
         {
            dsmask += "x";
         }
         if(dmask & 2)
         {
            dsmask += "y";
         }
         if(dmask & 4)
         {
            dsmask += "z";
         }
         if(dmask & 8)
         {
            dsmask += "w";
         }
         return getData(data) + index + "." + dsmask;
      }
      
      private static function getSource(bytes:ByteArray) : String
      {
         var index:int = int(bytes.readUnsignedShort());
         var indirect:int = int(bytes.readUnsignedByte());
         var mask:int = int(bytes.readUnsignedByte());
         var data:int = int(bytes.readUnsignedByte());
         var rType:int = int(bytes.readUnsignedByte());
         var rSelect:int = int(bytes.readUnsignedByte());
         var rMode:int = int(bytes.readUnsignedByte());
         if(rMode > 0)
         {
            return getData(data) + "[" + getData(rType) + index + "." + "xyzw".charAt(rSelect) + "+" + indirect + "]" + "." + maskToString(mask);
         }
         return getData(data) + index + "." + maskToString(mask);
      }
      
      private static function getSampler(bytes:ByteArray) : String
      {
         var index:int = int(bytes.readUnsignedShort());
         var bias:int = bytes.readByte();
         bytes.readByte();
         var flags:uint = bytes.readUnsignedInt();
         var filter:uint = uint(flags >> 28);
         var mip:uint = uint(flags >> 24 & 0x0F);
         var wrap:uint = uint(flags >> 20 & 0x0F);
         var special:uint = uint(flags >> 16 & 0x0F);
         var type:uint = uint(flags >> 12 & 0x0F);
         var format:uint = uint(flags >> 8 & 0x0F);
         var fs:String = "fs" + index + " <";
         fs += ["fNearest","fLinear"][filter];
         fs += "," + ["mNone","mNearest","mLinear"][mip];
         fs += "," + ["wClamp","wRepeat"][wrap];
         fs += "," + ["2d","cube"][type];
         fs += "," + ["rgba","compressed","compressedAlpha"][format];
         fs += ",b:" + bias;
         return fs + ">";
      }
      
      private static function getData(value:int) : String
      {
         switch(value)
         {
            case 0:
               return "va";
            case 1:
               return _state == 0 ? "vc" : "fc";
            case 2:
               return _state == 0 ? "vt" : "ft";
            case 3:
               return _state == 0 ? "vo" : "fo";
            case 4:
               return "vi";
            case 5:
               return "fs";
            case 6:
               return "fd";
            default:
               return "?";
         }
      }
      
      private static function maskToString(mask:int) : String
      {
         var m:String = null;
         var b:String = "xyzw";
         m = b.charAt(mask & 3);
         m += b.charAt(mask >> 2 & 3);
         m += b.charAt(mask >> 4 & 3);
         return m + b.charAt(mask >> 6 & 3);
      }
   }
}

