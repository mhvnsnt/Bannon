package
{
   import flash.display.MovieClip;
   import flash.text.TextField;
   
   [Embed(source="/_assets/assets.swf", symbol="symbol360")]
   public dynamic class TrainingMeter extends MovieClip
   {
      
      public var LevelA:MovieClip;
      
      public var LevelB:MovieClip;
      
      public var LevelC:MovieClip;
      
      public var Meter:MovieClip;
      
      public var Millisecs:TextField;
      
      public var MillisecsOutline:TextField;
      
      public var Secs:TextField;
      
      public var SecsOutline:TextField;
      
      public function TrainingMeter()
      {
         super();
      }
   }
}

