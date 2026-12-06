package flare.system
{
   import flash.events.IEventDispatcher;
   
   public interface ILibraryExternalItem extends ILibraryItem, IEventDispatcher
   {
      
      function get bytesTotal() : uint;
      
      function get bytesLoaded() : uint;
      
      function get loaded() : Boolean;
      
      function get request() : *;
      
      function load() : void;
      
      function close() : void;
   }
}

