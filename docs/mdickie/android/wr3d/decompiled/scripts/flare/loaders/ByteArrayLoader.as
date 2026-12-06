package flare.loaders
{
   import flare.system.*;
   import flash.events.*;
   import flash.net.*;
   import flash.utils.*;
   
   public class ByteArrayLoader extends EventDispatcher implements ILibraryExternalItem
   {
      
      private var _loaded:Boolean;
      
      private var _request:*;
      
      private var _loader:URLLoader;
      
      private var _bytesLoaded:uint;
      
      private var _bytesTotal:uint;
      
      public var name:String;
      
      public function ByteArrayLoader(request:*)
      {
         super();
         this._request = request;
         this.name = this._request;
         if(this._request is String)
         {
            this._request = this._request.replace(new RegExp("\\\\","g"),"/");
         }
         else if(this._request is ByteArray)
         {
            this._bytesLoaded = this._request.length;
            this._bytesTotal = this._request.length;
            this._request.endian = Endian.LITTLE_ENDIAN;
            this._loaded = true;
         }
      }
      
      public function get request() : *
      {
         return this._request;
      }
      
      public function get bytesTotal() : uint
      {
         return this._loader ? this._loader.bytesTotal : this._bytesTotal;
      }
      
      public function get bytesLoaded() : uint
      {
         return this._loader ? this._loader.bytesLoaded : this._bytesLoaded;
      }
      
      public function get loaded() : Boolean
      {
         return this._loaded;
      }
      
      public function load() : void
      {
         if(this._loaded || Boolean(this._loader))
         {
            return;
         }
         if(this._request is String)
         {
            this._loader = new URLLoader();
            this._loader.dataFormat = URLLoaderDataFormat.BINARY;
            this._loader.addEventListener("progress",this.progressEvent,false,0,true);
            this._loader.addEventListener("complete",this.completeEvent,false,0,true);
            this._loader.load(new URLRequest(this._request));
         }
      }
      
      public function close() : void
      {
         if(this._loader)
         {
            this._loader.close();
         }
         this._loader = null;
      }
      
      public function dispose() : void
      {
         this._loader = null;
         this._request = null;
      }
      
      public function get data() : *
      {
         return this._request is ByteArray ? this._request : this._loader.data;
      }
      
      private function completeEvent(e:Event) : void
      {
         this._loaded = true;
         this._loader.data.endian = Endian.LITTLE_ENDIAN;
         dispatchEvent(e);
      }
      
      private function progressEvent(e:Event) : void
      {
         dispatchEvent(e);
      }
   }
}

