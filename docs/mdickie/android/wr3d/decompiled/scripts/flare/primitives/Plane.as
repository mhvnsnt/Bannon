package flare.primitives
{
   import flare.basic.*;
   import flare.core.*;
   import flare.materials.*;
   import flare.system.*;
   import flare.utils.*;
   import flash.display.*;
   import flash.display3D.*;
   import flash.geom.*;
   
   public class Plane extends Mesh3D
   {
      
      private var _width:Number;
      
      private var _height:Number;
      
      private var _segments:int;
      
      private var _axis:String;
      
      public function Plane(name:String = "", width:Number = 10, height:Number = 10, segments:int = 1, material:Material3D = null, axis:String = "+xy")
      {
         var i:* = 0;
         var u:Number = NaN;
         var v:Number = NaN;
         var x:Number = NaN;
         var y:Number = NaN;
         var surf:Surface3D = null;
         var max:Number = NaN;
         var hwidth:Number = NaN;
         var hheight:Number = NaN;
         super(name);
         this._axis = axis;
         this._segments = segments;
         this._height = height;
         this._width = width;
         if(!material)
         {
            material = new Shader3D(name + "_material");
         }
         surfaces[0] = new Surface3D();
         surfaces[0].addVertexData(Surface3D.POSITION);
         surfaces[0].addVertexData(Surface3D.NORMAL);
         surfaces[0].addVertexData(Surface3D.UV0);
         surfaces[0].vertexVector = new Vector.<Number>();
         surfaces[0].indexVector = new Vector.<uint>();
         var matrix:Matrix3D = new Matrix3D();
         if(axis == "+xy")
         {
            Matrix3DUtils.setOrientation(matrix,new Vector3D(0,0,-1));
         }
         else if(axis == "-xy")
         {
            Matrix3DUtils.setOrientation(matrix,new Vector3D(0,0,1));
         }
         else if(axis == "+xz")
         {
            Matrix3DUtils.setOrientation(matrix,new Vector3D(0,1,0));
         }
         else if(axis == "-xz")
         {
            Matrix3DUtils.setOrientation(matrix,new Vector3D(0,-1,0));
         }
         else if(axis == "+yz")
         {
            Matrix3DUtils.setOrientation(matrix,new Vector3D(1,0,0));
         }
         else if(axis == "-yz")
         {
            Matrix3DUtils.setOrientation(matrix,new Vector3D(-1,0,0));
         }
         else
         {
            Matrix3DUtils.setOrientation(matrix,new Vector3D(0,0,-1));
         }
         Matrix3DUtils.setScale(matrix,width,height,1);
         var raw:Vector.<Number> = matrix.rawData;
         var normal:Vector3D = Matrix3DUtils.getDir(matrix);
         var surface:Surface3D = surfaces[0];
         i = 0;
         for(v = 0; v <= segments; v++)
         {
            for(u = 0; u <= segments; u++)
            {
               x = u / segments - 0.5;
               y = v / segments - 0.5;
               surface.vertexVector.push(x * raw[0] + y * raw[4] + raw[12],x * raw[1] + y * raw[5] + raw[13],x * raw[2] + y * raw[6] + raw[14],normal.x,normal.y,normal.z,1 - u / segments,1 - v / segments);
               i++;
            }
         }
         i = 0;
         for(v = 0; v < segments; v++)
         {
            for(u = 0; u < segments; u++)
            {
               var _loc20_:Number;
               surface.indexVector[_loc20_ = i++] = u + 1 + v * (segments + 1);
               var _loc21_:Number;
               surface.indexVector[_loc21_ = i++] = u + 1 + (v + 1) * (segments + 1);
               var _loc22_:Number;
               surface.indexVector[_loc22_ = i++] = u + (v + 1) * (segments + 1);
               var _loc23_:Number;
               surface.indexVector[_loc23_ = i++] = u + v * (segments + 1);
               var _loc24_:Number;
               surface.indexVector[_loc24_ = i++] = u + 1 + v * (segments + 1);
               var _loc25_:Number;
               surface.indexVector[_loc25_ = i++] = u + (v + 1) * (segments + 1);
            }
         }
         surface.material = material;
         for each(surf in surfaces)
         {
            surf.updateBoundings();
         }
         max = Math.max(width,height) * 0.5;
         hwidth = width * 0.5;
         hheight = height * 0.5;
         bounds = new Boundings3D();
         bounds.max.setTo(hwidth,hheight,0);
         if(this._axis.indexOf("xy") != -1)
         {
            bounds.min.setTo(-hwidth,-hheight,0);
         }
         else if(this._axis.indexOf("xz") != -1)
         {
            bounds.max.setTo(hwidth,0,hheight);
            bounds.min.setTo(-hwidth,0,-hheight);
         }
         else if(this._axis.indexOf("yz") != -1)
         {
            bounds.max.setTo(0,hwidth,hheight);
            bounds.min.setTo(0,-hwidth,-hheight);
         }
         bounds.length = bounds.max.subtract(bounds.min);
         bounds.radius = Vector3D.distance(bounds.center,bounds.max);
      }
      
      public function get axis() : String
      {
         return this._axis;
      }
      
      public function get segments() : int
      {
         return this._segments;
      }
      
      public function get height() : Number
      {
         return this._height;
      }
      
      public function get width() : Number
      {
         return this._width;
      }
   }
}

