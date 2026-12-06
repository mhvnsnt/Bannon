package flare.basic
{
   import flare.system.Input3D;
   import flare.utils.Vector3DUtils;
   import flash.display.DisplayObjectContainer;
   import flash.events.Event;
   import flash.events.EventPhase;
   import flash.geom.Vector3D;
   
   public class Viewer3D extends Scene3D
   {
      
      private var _out:Vector3D = new Vector3D();
      
      private var _drag:Boolean;
      
      private var _spinX:Number = 0;
      
      private var _spinY:Number = 0;
      
      private var _spinZ:Number = 0;
      
      public var smooth:Number;
      
      public var speedFactor:Number;
      
      public function Viewer3D(container:DisplayObjectContainer, file:String = "", smooth:Number = 1, speedFactor:Number = 0.5)
      {
         super(container,file);
         if(smooth > 1)
         {
            throw new Error("Smooth value should be between 0 and 1.");
         }
         this.smooth = smooth;
         this.speedFactor = speedFactor;
         addEventListener(Scene3D.UPDATE_EVENT,this.updateEvent,false,0,true);
      }
      
      private function updateEvent(e:Event) : void
      {
         if(Input3D.eventPhase > EventPhase.AT_TARGET)
         {
            return;
         }
         if(Input3D.mouseUp)
         {
            this._drag = false;
         }
         if(this._drag)
         {
            if(Input3D.keyDown(Input3D.SPACE))
            {
               camera.translateX(-Input3D.mouseXSpeed * camera.getPosition().length / 300);
               camera.translateY(Input3D.mouseYSpeed * camera.getPosition().length / 300);
            }
            else
            {
               this._spinX += Input3D.mouseXSpeed * this.smooth * this.speedFactor;
               this._spinY += Input3D.mouseYSpeed * this.smooth * this.speedFactor;
            }
         }
         if(Input3D.delta != 0 && viewPort.contains(Input3D.mouseX,Input3D.mouseY))
         {
            this._spinZ = (camera.getPosition(false,this._out).length + 0.1) * this.speedFactor * Input3D.delta / 20;
         }
         camera.translateZ(this._spinZ);
         camera.rotateY(this._spinX,false,Vector3DUtils.ZERO);
         camera.rotateX(this._spinY,true,Vector3DUtils.ZERO);
         this._spinX *= 1 - this.smooth;
         this._spinY *= 1 - this.smooth;
         this._spinZ *= 1 - this.smooth;
         if(Boolean(Input3D.mouseHit) && viewPort.contains(Input3D.mouseX,Input3D.mouseY))
         {
            this._drag = true;
         }
      }
   }
}

