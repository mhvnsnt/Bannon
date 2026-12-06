package flare.loaders
{
   import flare.basic.*;
   import flare.core.*;
   import flare.materials.filters.*;
   import flare.system.*;
   import flash.events.*;
   import flash.net.*;
   import flash.utils.*;
   
   public class Flare3DLoader extends Pivot3D implements ILibraryExternalItem
   {
      
      private var _request:*;
      
      private var _parent:Pivot3D;
      
      private var _sceneContext:Scene3D;
      
      private var _loader:ILibraryExternalItem;
      
      private var _stream:URLStream;
      
      private var _resourcesPath:String = "";
      
      private var _format:String = "f3d";
      
      internal var magic:String;
      
      internal var version:int;
      
      public function Flare3DLoader(request:*, parent:Pivot3D = null, sceneContext:Scene3D = null)
      {
         this._request = request;
         if(request is String)
         {
            this._format = request.substr(request.lastIndexOf(".") + 1).toLowerCase();
            request = request.replace(new RegExp("\\\\","g"),"/");
            name = request.substr(request.lastIndexOf("/") + 1);
            if(request.lastIndexOf("/") != -1)
            {
               this._resourcesPath = request.substr(0,request.lastIndexOf("/") + 1);
            }
         }
         else
         {
            name = getQualifiedClassName(request);
         }
         this._parent = parent || this;
         this._sceneContext = sceneContext;
         super(name || request);
      }
      
      public function get request() : *
      {
         return this._request;
      }
      
      public function get bytesTotal() : uint
      {
         return this._loader ? this._loader.bytesTotal : 0;
      }
      
      public function get bytesLoaded() : uint
      {
         return this._loader ? this._loader.bytesLoaded : 0;
      }
      
      public function get loaded() : Boolean
      {
         return this._loader ? this._loader.loaded : false;
      }
      
      public function load() : void
      {
         if(this._stream)
         {
            return;
         }
         if(this._request is ByteArray)
         {
            this.loadBytes(this._request as ByteArray);
         }
         else if(this._request is Class)
         {
            this.loadBytes(new (this._request as Class)() as ByteArray);
         }
         else
         {
            this._stream = new URLStream();
            this._stream.addEventListener("ioError",dispatchEvent,false,0,true);
            this._stream.addEventListener("progress",this.progressEvent,false,0,true);
            this._stream.load(new URLRequest(this._request));
         }
      }
      
      public function close() : void
      {
         if(this._stream)
         {
            this._stream.close();
         }
      }
      
      private function progressEvent(e:Event) : void
      {
         if(Boolean(!this._loader) && Boolean(this._stream) && this._stream.bytesAvailable >= 13)
         {
            this._stream.removeEventListener("progress",this.progressEvent);
            this.parse(this._stream);
         }
         dispatchEvent(e);
      }
      
      private function loadBytes(bytes:ByteArray) : void
      {
         this.parse(bytes);
      }
      
      private function parse(bytes:IDataInput) : void
      {
         var loaderClass:String = null;
         bytes.endian = Endian.LITTLE_ENDIAN;
         if(this._format == "f3d")
         {
            this.magic = bytes.readMultiByte(3,"");
            this.version = bytes.readShort();
            if(this.magic == "C3D" || this.magic == "F3D")
            {
               if(this.version < 20)
               {
                  loaderClass = "flare.loaders::Flare3DLoader1";
               }
               else if(this.version < 30)
               {
                  loaderClass = "flare.loaders::Flare3DLoader2";
               }
               else if(this.version < 40)
               {
                  loaderClass = "flare.loaders::Flare3DLoader3";
               }
            }
            else
            {
               this.magic = null;
            }
         }
         if(!this.magic || this._format == "zf3d")
         {
            this.magic = "zf3d";
            this.version = 1;
            loaderClass = "flare.loaders::ZF3DLoader";
         }
         try
         {
            this._loader = new (getDefinitionByName(loaderClass) as Class)(bytes,this._parent,this._sceneContext);
         }
         catch(e:*)
         {
            throw new Error(loaderClass + " class was not found.");
         }
         this._loader.addEventListener("progress",dispatchEvent,false,0,true);
         this._loader.addEventListener("complete",this.completeEvent,false,0,true);
         this._loader["magic"] = this.magic;
         this._loader["version"] = this.version;
         this._loader["resourcesPath"] = this._resourcesPath;
         this._loader.load();
      }
      
      override public function dispose() : void
      {
         if(this._loader)
         {
            this._loader.dispose();
         }
         this._request = null;
         this._sceneContext = null;
         this._stream = null;
         this._loader = null;
         super.dispose();
      }
      
      private function completeEvent(e:Event) : void
      {
         this._parent.play();
         dispatchEvent(e);
      }
      
      public function get activeCamera() : Camera3D
      {
         return this._loader["activeCamera"];
      }
   }
}

