package flare.utils
{
   import flash.display.*;
   import flash.filters.*;
   import flash.geom.*;
   import flash.utils.*;
   
   public class Texture3DUtils
   {
      
      private static var shader:Shader;
      
      private static var filter:ShaderFilter;
      
      private static var NormalMap:Class = Texture3DUtils_NormalMap;
      
      public function Texture3DUtils()
      {
         super();
      }
      
      public static function toNormalMap(bitmapData:BitmapData, x:Number = 1, y:Number = 1) : BitmapData
      {
         shader = new Shader(new NormalMap());
         shader.data.x.value = [x];
         shader.data.y.value = [y];
         filter = new ShaderFilter(shader);
         bitmapData.applyFilter(bitmapData,bitmapData.rect,new Point(),filter);
         return bitmapData;
      }
      
      public static function extractCubeMap(bitmapData:BitmapData) : Array
      {
         var data:Array = null;
         var b:BitmapData = null;
         var images:Array = [];
         var m:Matrix = new Matrix();
         var bmp:BitmapData = bitmapData;
         var size:int = bmp.width > bmp.height ? int(bmp.width / 4) : int(bmp.width / 3);
         if(bmp.width > bmp.height)
         {
            data = [2,1,0,0,1,0,1,0,0,1,2,0,1,1,0,3,1,0];
         }
         else
         {
            data = [2,1,0,0,1,0,1,0,0,1,2,0,1,1,0,2,4,Math.PI];
         }
         for(var i:int = 0; i < 6; i++)
         {
            if(bmp.width == bmp.height)
            {
               b = bmp;
            }
            else
            {
               b = new BitmapData(size,size,bmp.transparent,0);
               m.identity();
               m.translate(-size * data[i * 3],-size * data[i * 3 + 1]);
               m.rotate(data[i * 3 + 2]);
               b.fillRect(b.rect,0);
               b.draw(bmp,m);
            }
            images.push(b);
         }
         return images;
      }
   }
}

