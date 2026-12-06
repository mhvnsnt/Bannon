package
{
   import flash.display.BitmapData;
   
   [Embed(source="/_assets/168_CardBG.jpg")]
   public dynamic class CardBG extends BitmapData
   {
      
      public function CardBG(w:int = 600, h:int = 400)
      {
         super(w,h);
      }
   }
}

