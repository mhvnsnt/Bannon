package flare.materials
{
   import flare.basic.*;
   import flare.core.*;
   import flare.flsl.*;
   import flare.materials.filters.*;
   import flare.system.*;
   import flash.display.*;
   import flash.display3D.*;
   import flash.events.*;
   import flash.utils.*;
   
   public class Shader3D extends FLSLMaterial
   {
      
      private static var shader:FLSLShader;
      
      private static var shaders:Class = Shader3D_shaders;
      
      private static var topLevel:Class = Shader3D_topLevel;
      
      public static const VERTEX_NORMAL:FLSLFilter = new TransformFilter();
      
      public static const VERTEX_SKIN:FLSLFilter = new SkinTransformFilter(Device3D.maxBonesPerVertex);
      
      public static var globalFilters:Array = [];
      
      public var libs:Array = [];
      
      private var _filters:Array;
      
      private var _postLightFilters:Array;
      
      private var _enableLights:Boolean;
      
      private var _transform:FLSLFilter;
      
      private var _changeState:Boolean;
      
      public function Shader3D(name:String = "", filters:Array = null, enableLights:Boolean = true, transform:FLSLFilter = null)
      {
         super(name);
         this._enableLights = enableLights;
         this._transform = transform || VERTEX_NORMAL;
         this.filters = filters;
      }
      
      override public function dispose() : void
      {
         this._filters = null;
         this._transform = null;
         super.dispose();
      }
      
      public function getFilterByClass(filterClass:Class) : *
      {
         if(!this._filters)
         {
            return null;
         }
         for(var i:int = 0; i < this._filters.length; i++)
         {
            if(this._filters[i] is filterClass)
            {
               return this._filters[i];
            }
         }
         return null;
      }
      
      public function removeFilterByClass(filterClass:Class) : Boolean
      {
         if(!this._filters)
         {
            return false;
         }
         for(var i:int = 0; i < this._filters.length; i++)
         {
            if(this._filters[i] is filterClass)
            {
               this._filters.splice(i,1);
               return true;
            }
         }
         return false;
      }
      
      public function duplicate() : Shader3D
      {
         var i:int = 0;
         var m:Shader3D = this.clone() as Shader3D;
         if(this.filters)
         {
            for(i = 0; i < this.filters.length; i++)
            {
               m.filters[i] = this.filters[i].clone();
            }
         }
         return m;
      }
      
      override public function clone() : Material3D
      {
         var i:int = 0;
         var e:int = 0;
         var pre:Array = [];
         if(this.filters)
         {
            i = 0;
            while(i < this.filters.length)
            {
               pre.push(this.filters[i]);
               i++;
            }
         }
         var post:Array = [];
         if(this.postLightFilters)
         {
            e = 0;
            while(e < this.postLightFilters.length)
            {
               post.push(this.postLightFilters[e]);
               e++;
            }
         }
         var m:Shader3D = new Shader3D(name,pre,this._enableLights,this._transform);
         m.postLightFilters = post;
         m.transparent = transparent;
         m.depthWrite = depthWrite;
         m.cullFace = cullFace;
         m.sourceFactor = sourceFactor;
         m.destFactor = destFactor;
         m.twoSided = twoSided;
         return m;
      }
      
      override protected function context3DEvent(e:Event = null) : void
      {
         if(!programs)
         {
            this.build();
         }
         super.context3DEvent(e);
         dispatchEvent(new Event(Event.CHANGE));
      }
      
      override public function rebuild() : void
      {
         this.filters = this.filters;
      }
      
      override public function build() : void
      {
         var filter:FLSLFilter = null;
         var pass:int = 0;
         var byteCode:ByteArray = null;
         var vtx:uint = 0;
         var frg:uint = 0;
         var index:* = 0;
         var p:FLSLProgram = null;
         var scope:FLSLScope = null;
         if(!scene)
         {
            return;
         }
         var prgFilters:Array = this._filters ? this._filters.concat() : [];
         var lightFilter:LightFilter = scene ? scene.lights : Device3D.scene.lights;
         if(Boolean(globalFilters) && globalFilters.length > 0)
         {
            prgFilters = prgFilters.concat(globalFilters);
         }
         if(this._enableLights && Boolean(scene.lights))
         {
            prgFilters.push(lightFilter);
         }
         if(this._postLightFilters)
         {
            prgFilters = prgFilters.concat(this._postLightFilters);
         }
         prgFilters.unshift(this._transform);
         if(!shader)
         {
            shader = new FLSLShader("topLevel");
            shader.bind(new topLevel());
            shader.bind(new shaders());
            for each(byteCode in this.libs)
            {
               shader.bind(byteCode);
            }
         }
         var prg:Vector.<FLSLProgram> = new Vector.<FLSLProgram>();
         var passes:int = 1;
         for each(filter in prgFilters)
         {
            if(filter.passes > passes)
            {
               passes = filter.passes;
            }
         }
         this.flags = 0;
         for(pass = 0; pass < passes; pass++)
         {
            shader.init(pass);
            vtx = 0;
            frg = 0;
            index = 0;
            for each(filter in prgFilters)
            {
               if(!(filter != this._transform && filter.passes <= pass && pass > 0))
               {
                  if(filter.enabled)
                  {
                     filter.init(this,index++,pass);
                     shader.process(filter);
                     if(shader.outputVertex != vtx)
                     {
                        vtx = shader.outputVertex;
                     }
                     if(shader.outputFragment != frg)
                     {
                        if(Boolean(frg) && Boolean(filter.blendMode))
                        {
                           scope = filter.getScope(filter.blendMode) || shader.getScope("flare.blendMode." + filter.blendMode);
                           if(scope)
                           {
                              shader.outputFragment = scope.call("",[shader.outputFragment,frg]);
                           }
                        }
                        frg = shader.outputFragment;
                     }
                  }
               }
            }
            if(!frg)
            {
               frg = shader.call("flare.undefined");
            }
            shader.call("flare.setVertex",[vtx]);
            shader.call("flare.setFragment",[frg]);
            p = shader.build();
            if(p)
            {
               prg.push(p);
            }
         }
         programs = prg;
         for each(filter in prgFilters)
         {
            filter.addEventListener("build",this.buildEvent,false,0,true);
         }
         Device3D.lastMaterial = null;
      }
      
      override public function draw(pivot:Pivot3D, surf:Surface3D, firstIndex:int = 0, count:int = -1) : void
      {
         if(!_scene)
         {
            upload(pivot.scene);
         }
         var prg:Vector.<FLSLProgram> = programs;
         if(!prg)
         {
            return;
         }
         prg[0].depthCompare = depthCompare;
         prg[0].depthWrite = depthWrite;
         prg[0].sourceFactor = sourceFactor;
         prg[0].destFactor = destFactor;
         prg[0].cullFace = cullFace;
         super.draw(pivot,surf,firstIndex,count);
      }
      
      public function get enableLights() : Boolean
      {
         return this._enableLights;
      }
      
      public function set enableLights(value:Boolean) : void
      {
         if(value == this._enableLights)
         {
            return;
         }
         this._enableLights = value;
         this.filters = this._filters;
      }
      
      public function get filters() : Array
      {
         return this._filters;
      }
      
      public function set filters(value:Array) : void
      {
         var filter:FLSLFilter = null;
         for each(filter in this._filters)
         {
            if(filter)
            {
               filter.removeEventListener("build",this.buildEvent);
            }
         }
         this._filters = value || [];
         programs = null;
         if(scene)
         {
            this.context3DEvent(null);
         }
      }
      
      public function get postLightFilters() : Array
      {
         return this._postLightFilters;
      }
      
      public function set postLightFilters(value:Array) : void
      {
         this._postLightFilters = value;
         programs = null;
         if(scene)
         {
            this.context3DEvent(null);
         }
      }
      
      private function buildEvent(e:Event) : void
      {
         this.filters = this._filters;
      }
      
      public function get transform() : FLSLFilter
      {
         return this._transform;
      }
      
      public function set transform(value:FLSLFilter) : void
      {
         this._transform = value;
         this.filters = this._filters;
      }
   }
}

