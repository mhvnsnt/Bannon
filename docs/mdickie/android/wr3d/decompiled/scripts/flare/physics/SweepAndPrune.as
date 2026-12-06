package flare.physics
{
   import flare.physics.colliders.*;
   
   internal class SweepAndPrune implements IBroadPhase
   {
      
      private var _collisions:Vector.<ICollision>;
      
      private var _colliders:Vector.<Collider>;
      
      private var _axisVector:Vector.<Vector.<Collider>>;
      
      private var _sortAxis:int;
      
      private var _count:int;
      
      private var _axis:int = 0;
      
      public function SweepAndPrune(collisions:Vector.<ICollision>)
      {
         super();
         this._collisions = collisions;
         this._colliders = new Vector.<Collider>();
         this._axisVector = new Vector.<Vector.<Collider>>(3,true);
         this._axisVector[0] = new Vector.<Collider>(Physics.MAX_COLLIDERS,true);
         this._axisVector[1] = new Vector.<Collider>(Physics.MAX_COLLIDERS,true);
         this._axisVector[2] = new Vector.<Collider>(Physics.MAX_COLLIDERS,true);
      }
      
      public function addCollider(collider:Collider) : Boolean
      {
         this._axisVector[0][this._count] = collider;
         this._axisVector[1][this._count] = collider;
         this._axisVector[2][this._count] = collider;
         this._colliders[this._count] = collider;
         ++this._count;
         return true;
      }
      
      public function removeCollider(collider:Collider) : Boolean
      {
         this.removeFromAxis(collider,this._axisVector[0]);
         this.removeFromAxis(collider,this._axisVector[1]);
         this.removeFromAxis(collider,this._axisVector[2]);
         var index:int = this._colliders.indexOf(collider);
         if(index != -1)
         {
            --this._count;
            this._colliders.splice(index,1);
            return true;
         }
         return false;
      }
      
      private function removeFromAxis(collider:Collider, colliders:Vector.<Collider>) : void
      {
         var idx:int = -1;
         for(var i:int = 0; i < this._count; i++)
         {
            if(colliders[i] == collider)
            {
               idx = i;
               break;
            }
         }
         if(idx == -1)
         {
            return;
         }
         for(var j:int = idx; j < this._count - 1; j++)
         {
            colliders[j] = colliders[j + 1];
         }
         colliders[this._count] = null;
      }
      
      public function test(contacts:Vector.<Contact>) : int
      {
         if(this._axis != -1)
         {
            this._sortAxis = this._axis;
         }
         switch(this._sortAxis)
         {
            case 0:
               this.insertX(this._axisVector[0]);
               return this.sweepX(this._axisVector[0],contacts);
            case 1:
               this.insertY(this._axisVector[1]);
               return this.sweepY(this._axisVector[1],contacts);
            case 2:
               this.insertZ(this._axisVector[2]);
               return this.sweepZ(this._axisVector[2],contacts);
            default:
               throw "Invalid axis (" + this._sortAxis + ")";
         }
      }
      
      private function sweepX(colliders:Vector.<Collider>, contacts:Vector.<Contact>) : int
      {
         var c:Number = NaN;
         var s0:Collider = null;
         var j:int = 0;
         var s1:Collider = null;
         var mx:Number = 0;
         var my:Number = 0;
         var mz:Number = 0;
         var mx2:Number = 0;
         var my2:Number = 0;
         var mz2:Number = 0;
         var numContacts:int = 0;
         for(var i:int = 0; i < this._count; i++)
         {
            s0 = colliders[i];
            if(s0.enabled)
            {
               c = s0.minX + s0.maxX;
               mx += c;
               mx2 += c * c;
               c = s0.minY + s0.maxY;
               my += c;
               my2 += c * c;
               c = s0.minZ + s0.maxZ;
               mz += c;
               mz2 += c * c;
               j = i;
               while(++j < this._count)
               {
                  s1 = colliders[j];
                  if(s0.maxX < s1.minX)
                  {
                     break;
                  }
                  if(!(s0.isStatic && s1.isStatic))
                  {
                     if(!(s0.sleeping && s1.sleeping))
                     {
                        if(!(Boolean(s0.parent) && Boolean(s1.parent) && s0.parent == s1.parent))
                        {
                           if((s0.groups & s1.groups) != 0)
                           {
                              if(!(s0.maxY < s1.minY || s0.minY > s1.maxY || s0.maxZ < s1.minZ || s0.minZ > s1.maxZ))
                              {
                                 if(s0.shape <= s1.shape)
                                 {
                                    numContacts = this._collisions[s0.shape | s1.shape].test(s0,s1,contacts,numContacts);
                                 }
                                 else
                                 {
                                    numContacts = this._collisions[s0.shape | s1.shape].test(s1,s0,contacts,numContacts);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
         var invNum:Number = 1 / this._count;
         mx = mx2 - mx * mx * invNum;
         my = my2 - my * my * invNum;
         mz = mz2 - mz * mz * invNum;
         if(mx > my && mx > mz)
         {
            this._sortAxis = 0;
         }
         else if(my > mx && my > mz)
         {
            this._sortAxis = 1;
         }
         else if(mz > mx && mz > my)
         {
            this._sortAxis = 2;
         }
         return numContacts;
      }
      
      private function sweepY(colliders:Vector.<Collider>, contacts:Vector.<Contact>) : int
      {
         var c:Number = NaN;
         var s0:Collider = null;
         var j:int = 0;
         var s1:Collider = null;
         var mx:Number = 0;
         var my:Number = 0;
         var mz:Number = 0;
         var mx2:Number = 0;
         var my2:Number = 0;
         var mz2:Number = 0;
         var numContacts:int = 0;
         for(var i:int = 0; i < this._count; i++)
         {
            s0 = colliders[i];
            if(s0.enabled)
            {
               c = s0.minX + s0.maxX;
               mx += c;
               mx2 += c * c;
               c = s0.minY + s0.maxY;
               my += c;
               my2 += c * c;
               c = s0.minZ + s0.maxZ;
               mz += c;
               mz2 += c * c;
               j = i;
               while(++j < this._count)
               {
                  s1 = colliders[j];
                  if(s0.maxY < s1.minY)
                  {
                     break;
                  }
                  if(!(s0.isStatic && s1.isStatic))
                  {
                     if(!(s0.sleeping && s1.sleeping))
                     {
                        if(!(Boolean(s0.parent) && Boolean(s1.parent) && s0.parent == s1.parent))
                        {
                           if((s0.groups & s1.groups) != 0)
                           {
                              if(!(s0.maxX < s1.minX || s0.minX > s1.maxX || s0.maxZ < s1.minZ || s0.minZ > s1.maxZ))
                              {
                                 if(s0.shape <= s1.shape)
                                 {
                                    numContacts = this._collisions[s0.shape | s1.shape].test(s0,s1,contacts,numContacts);
                                 }
                                 else
                                 {
                                    numContacts = this._collisions[s0.shape | s1.shape].test(s1,s0,contacts,numContacts);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
         var invNum:Number = 1 / this._count;
         mx = mx2 - mx * mx * invNum;
         my = my2 - my * my * invNum;
         mz = mz2 - mz * mz * invNum;
         if(mx > my && mx > mz)
         {
            this._sortAxis = 0;
         }
         else if(my > mx && my > mz)
         {
            this._sortAxis = 1;
         }
         else if(mz > mx && mz > my)
         {
            this._sortAxis = 2;
         }
         return numContacts;
      }
      
      private function sweepZ(colliders:Vector.<Collider>, contacts:Vector.<Contact>) : int
      {
         var c:Number = NaN;
         var s0:Collider = null;
         var j:int = 0;
         var s1:Collider = null;
         var mx:Number = 0;
         var my:Number = 0;
         var mz:Number = 0;
         var mx2:Number = 0;
         var my2:Number = 0;
         var mz2:Number = 0;
         var numContacts:int = 0;
         for(var i:int = 0; i < this._count; i++)
         {
            s0 = colliders[i];
            if(s0.enabled)
            {
               c = s0.minX + s0.maxX;
               mx += c;
               mx2 += c * c;
               c = s0.minY + s0.maxY;
               my += c;
               my2 += c * c;
               c = s0.minZ + s0.maxZ;
               mz += c;
               mz2 += c * c;
               j = i;
               while(++j < this._count)
               {
                  s1 = colliders[j];
                  if(s0.maxZ < s1.minZ)
                  {
                     break;
                  }
                  if(!(s0.isStatic && s1.isStatic))
                  {
                     if(!(s0.sleeping && s1.sleeping))
                     {
                        if(!(Boolean(s0.parent) && Boolean(s1.parent) && s0.parent == s1.parent))
                        {
                           if((s0.groups & s1.groups) != 0)
                           {
                              if(!(s0.maxY < s1.minY || s0.minY > s1.maxY || s0.maxX < s1.minX || s0.minX > s1.maxX))
                              {
                                 if(s0.shape <= s1.shape)
                                 {
                                    numContacts = this._collisions[s0.shape | s1.shape].test(s0,s1,contacts,numContacts);
                                 }
                                 else
                                 {
                                    numContacts = this._collisions[s0.shape | s1.shape].test(s1,s0,contacts,numContacts);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
         var invNum:Number = 1 / this._count;
         mx = mx2 - mx * mx * invNum;
         my = my2 - my * my * invNum;
         mz = mz2 - mz * mz * invNum;
         if(mx > my && mx > mz)
         {
            this._sortAxis = 0;
         }
         else if(my > mx && my > mz)
         {
            this._sortAxis = 1;
         }
         else if(mz > mx && mz > my)
         {
            this._sortAxis = 2;
         }
         return numContacts;
      }
      
      private function insertX(colliders:Vector.<Collider>) : void
      {
         var i:int = 0;
         var j:* = 0;
         var e:* = 0;
         var min:Number = NaN;
         var collider:Collider = null;
         for(i = 1; i < this._count; i++)
         {
            collider = colliders[i];
            j = int(i - 1);
            e = i;
            min = collider.minX;
            while(j >= 0 && colliders[j].minX > min)
            {
               var _loc7_:Number;
               colliders[_loc7_ = e--] = colliders[j--];
            }
            colliders[e] = collider;
         }
      }
      
      private function insertY(colliders:Vector.<Collider>) : void
      {
         var i:int = 0;
         var j:* = 0;
         var e:* = 0;
         var min:Number = NaN;
         var collider:Collider = null;
         for(i = 1; i < this._count; i++)
         {
            collider = colliders[i];
            j = int(i - 1);
            e = i;
            min = collider.minY;
            while(j >= 0 && colliders[j].minY > min)
            {
               var _loc7_:Number;
               colliders[_loc7_ = e--] = colliders[j--];
            }
            colliders[e] = collider;
         }
      }
      
      private function insertZ(colliders:Vector.<Collider>) : void
      {
         var i:int = 0;
         var j:* = 0;
         var e:* = 0;
         var min:Number = NaN;
         var collider:Collider = null;
         for(i = 1; i < this._count; i++)
         {
            collider = colliders[i];
            j = int(i - 1);
            e = i;
            min = collider.minZ;
            while(j >= 0 && colliders[j].minZ > min)
            {
               var _loc7_:Number;
               colliders[_loc7_ = e--] = colliders[j--];
            }
            colliders[e] = collider;
         }
      }
      
      public function get axis() : int
      {
         return this._axis;
      }
      
      public function set axis(value:int) : void
      {
         this._axis = value;
      }
   }
}

