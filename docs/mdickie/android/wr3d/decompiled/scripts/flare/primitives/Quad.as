package flare.primitives
{
   import flare.basic.*;
   import flare.core.*;
   import flare.materials.*;
   import flare.system.*;
   import flash.geom.*;
   
   public class Quad extends Mesh3D
   {
      
      private var _x:Number;
      
      private var _y:Number;
      
      private var _width:Number;
      
      private var _height:Number;
      
      private var _surf:Surface3D;
      
      public var fullScreenMode:Boolean = true;
      
      public function Quad(name:String = "quad", x:Number = 0, y:Number = 0, width:Number = 100, height:Number = 100, fullScreenMode:Boolean = false, material:Material3D = null)
      {
         super(name);
         this._surf = new Surface3D();
         this._surf.addVertexData(Surface3D.POSITION);
         this._surf.addVertexData(Surface3D.UV0);
         this._surf.vertexVector = new Vector.<Number>();
         this._surf.indexVector = new Vector.<uint>();
         this._surf.vertexVector.push(-1,1,0,0,0);
         this._surf.vertexVector.push(1,1,0,1,0);
         this._surf.vertexVector.push(-1,-1,0,0,1);
         this._surf.vertexVector.push(1,-1,0,1,1);
         this._surf.indexVector.push(0,1,2,3,2,1);
         this._surf.material = material || new NullMaterial();
         surfaces.push(this._surf);
         this.setTo(x,y,width,height,fullScreenMode);
      }
      
      public function set material(value:Material3D) : void
      {
         this._surf.material = value;
      }
      
      public function get material() : Material3D
      {
         return this._surf.material;
      }
      
      public function setTo(x:Number, y:Number, width:Number, height:Number, fullScreenMode:Boolean = false) : void
      {
         this._x = x;
         this._y = y;
         this._width = width;
         this._height = height;
         this.fullScreenMode = fullScreenMode;
      }
      
      override public function draw(includeChildren:Boolean = true, material:Material3D = null) : void
      {
         var x:Number = NaN;
         var y:Number = NaN;
         var w:Number = NaN;
         var h:Number = NaN;
         if(!scene)
         {
            upload(Device3D.scene);
         }
         if(!visible)
         {
            return;
         }
         var v:Rectangle = scene.viewPort;
         x = this._x / v.width;
         y = this._y / v.height;
         w = this._width / v.width;
         h = this._height / v.height;
         if(this.fullScreenMode)
         {
            w = 1 - x - w;
            h = 1 - y - h;
         }
         transform.identity();
         transform.appendScale(w || 0.00001,h || 0.00001,1);
         transform.appendTranslation(-1 + w + x * 2,1 - h - y * 2,0);
         Device3D.worldViewProj.copyFrom(transform);
         Material3D(material || this._surf.material).draw(this,this._surf);
      }
   }
}

