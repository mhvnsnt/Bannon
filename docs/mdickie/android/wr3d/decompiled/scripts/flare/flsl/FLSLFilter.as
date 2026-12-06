package flare.flsl
{
   import flare.materials.*;
   import flash.display.*;
   import flash.events.*;
   import flash.utils.*;
   
   public class FLSLFilter extends FLSLScope implements IEventDispatcher
   {
      
      private var _byteCode:ByteArray;
      
      private var _blendMode:String;
      
      private var _techniqueName:String;
      
      private var _events:EventDispatcher;
      
      private var _passes:int;
      
      public var url:String;
      
      public var enabled:Boolean = true;
      
      public function FLSLFilter(byteCode:ByteArray = null, blendMode:String = "multiply", techniqueName:String = null)
      {
         super("topLevel");
         this._events = new EventDispatcher(this);
         this._byteCode = byteCode;
         this.blendMode = blendMode;
         if(this._byteCode)
         {
            bind(this._byteCode);
         }
         this.name = getQualifiedClassName(this);
         this.name = name.substr(name.indexOf("::") + 2) + ":topLevel";
         this.techniqueName = techniqueName;
      }
      
      public function clone() : FLSLFilter
      {
         var p:* = undefined;
         var f:FLSLFilter = new (Object(this).constructor as Class)();
         if(Object(this).constructor == FLSLFilter)
         {
            f.byteCode = this.byteCode;
            f.techniqueName = this.techniqueName;
         }
         for(p in params)
         {
            if(params[p] is FLSLSampler || params[p] is FLSLMatrix)
            {
               f.params[p].value = params[p].value;
            }
            else if(params[p].value)
            {
               f.params[p].value = params[p].value.concat();
            }
         }
         f.blendMode = this._blendMode;
         f.techniqueName = this._techniqueName;
         f.enabled = this.enabled;
         return f;
      }
      
      public function process(scope:FLSLShader) : void
      {
         var p:Array = null;
         var i:int = 0;
         var ns:FLSLScope = getScope(this._techniqueName);
         if(!ns)
         {
            return;
         }
         if(this.blendMode == null)
         {
            if(ns.varType == TECHNIQUE)
            {
               scope.call(this._techniqueName);
            }
            else if(scope.outputFragment)
            {
               p = [];
               i = 0;
               while(i < ns.paramCount)
               {
                  p.push(scope.outputFragment);
                  i++;
               }
               scope.outputFragment = ns.call("",p);
            }
         }
         else
         {
            scope.call(this._techniqueName);
         }
      }
      
      public function get blendMode() : String
      {
         return this._blendMode;
      }
      
      public function set blendMode(value:String) : void
      {
         if(value == "" || value == "null")
         {
            value = null;
         }
         this._blendMode = value;
      }
      
      public function get techniqueName() : String
      {
         return this._techniqueName;
      }
      
      public function set techniqueName(value:String) : void
      {
         this._passes = getPasses(value);
         if(value != this._techniqueName)
         {
            this._techniqueName = value;
            this.build();
         }
      }
      
      public function build() : void
      {
         this.dispatchEvent(new Event("build"));
      }
      
      public function get hash() : String
      {
         return getQualifiedClassName(this);
      }
      
      public function get byteCode() : ByteArray
      {
         return this._byteCode;
      }
      
      public function set byteCode(value:ByteArray) : void
      {
         if(value != this._byteCode)
         {
            this._byteCode = value;
            this._techniqueName = null;
            bind(this._byteCode);
         }
      }
      
      public function init(material:Material3D, index:int, pass:int) : void
      {
      }
      
      public function get passes() : int
      {
         return this._passes;
      }
      
      public function addEventListener(type:String, listener:Function, useCapture:Boolean = false, priority:int = 0, useWeakReference:Boolean = false) : void
      {
         this._events.addEventListener(type,listener,useCapture,priority,useWeakReference);
      }
      
      public function removeEventListener(type:String, listener:Function, useCapture:Boolean = false) : void
      {
         this._events.removeEventListener(type,listener,useCapture);
      }
      
      public function dispatchEvent(event:Event) : Boolean
      {
         return this._events.dispatchEvent(event);
      }
      
      public function hasEventListener(type:String) : Boolean
      {
         return this._events.hasEventListener(type);
      }
      
      public function willTrigger(type:String) : Boolean
      {
         return this._events.willTrigger(type);
      }
   }
}

