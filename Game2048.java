

import javax.swing.*;//gui componets,layout managers and graphics
import java.awt.*;//provides buttons,checkboxes and containers
import java.awt.event.KeyAdapter;//implements the KeyListener interface with default (empty) implementations for its methods: keyPressed, keyReleased, and keyTyped
import java.awt.event.KeyEvent;// describe a key press or key release event. It provides constants like enter,up,down etc., to represent the specific keys that are pressed or released
import java.util.ArrayList;//java collections framework 
import java.util.LinkedList;//implements the List interface using a doubly linked list data structure.
import java.util.List;//both arraylist and linkedlist



public class Game2048 extends JPanel 
{
//for background color, font, tile size, and margin

  private static final Color bg=new Color(0xbbada0);//background colour
  private static final String fn="Arial";//font name
  private static final int ts=56;//tile size
  private static final int tm=14;//tile margin
  private Tile[] myTiles;
  boolean w=false;//win
  boolean l=false;//lose
  int s=0;//score

//constructor used for game panel and key listeners
  public Game2048() 
{
    setPreferredSize(new Dimension(340, 400));
    setFocusable(true);

//adding key listener for player inputs
    addKeyListener(new KeyAdapter() 
{
      @Override
      public void keyPressed(KeyEvent e) 
{
        if (e.getKeyCode() == KeyEvent.VK_ENTER) 
{//press enter to reset/restart game
          resetGame();
        }
        if (!canMove()) 
{//if no more moves can be made, player loses
          l=true;
        }

        if (!w && !l) 
{//processing key press for movement if game isn't won or lost
          switch (e.getKeyCode()) 
{
            case KeyEvent.VK_LEFT://left arrow moves tiles left
              left();
              break;
            case KeyEvent.VK_RIGHT://right arrow moves tiles right
              right();
              break;
            case KeyEvent.VK_DOWN://down arrow moves tiles down
              down();
              break;
            case KeyEvent.VK_UP://up arrow moves tiles up
              up();
              break;
          }
        }

        if (!w && !canMove()) 
{//checking everytime if the player lost after the move
           l=true;
        }
//redrawing the game panel after the move
        repaint();
      }
    });

//initializing the game when the object is created
    resetGame();
  }

//resetting the game state (score, tiles, etc.)
  public void resetGame() 
{
    s=0;//reset score
    w=false;//reset win 
    l=false;//reset lose
    myTiles=new Tile[4*4];//size of tiles
    for (int i=0;i<myTiles.length;i++) 
{
      myTiles[i]=new Tile();//initializing each tile as empty
    }
    addTile();//add 2 tiles to game board
    addTile();
  }

  public void left()//move tiles to left
{
    boolean needAddTile=false;//flag to track if a new tile should be added after the move
    for (int i=0;i<4;i++) 
{//each row
      Tile[] line=getLine(i);//get current row of tiles
      Tile[] merged=mergeLine(moveLine(line));//move and merge tiles
      setLine(i,merged);//set new line back into tiles array
      if (!needAddTile && !compare(line,merged)) 
{
        needAddTile=true;//if line changed, a new tile needs to be added
      }
    }

    if (needAddTile) 
{
      addTile();//add a new tile if the board changed
    }
  }

  public void right() 
{ //moving tiles to the right by rotating the grid, moving left, and rotating back

    myTiles=rotate(180);//rotating the grid by 180 degrees
    left();//moving tiles to the left
    myTiles=rotate(180);//rotating the grid back to the original position
  }

  public void up() 
{//moving tiles to up by rotating the grid, moving left, and rotating back

    myTiles=rotate(270);//rotating the grid by 270 degrees
    left();//moving tiles to the left
    myTiles=rotate(90);//rotating the grid back to the original position
  }

  public void down() 
{//moving tiles down by rotating the grid, moving left, and rotating back

    myTiles=rotate(90);//rotating the grid by 90 degrees
    left();//moving tiles to the left
    myTiles=rotate(270);//rotating the grid back to the original position
  }

  private Tile tileAt(int x,int y) 
{//to the tile at a specific position (x, y)
    return myTiles[x+ y*4]; //accessing the tile based on 1D index (x + y*4)
  }

  private void addTile() 
{//adding a new tile to the game board at random empty position
    List<Tile> list=availableSpace();//getting list of empty tiles
    if (!availableSpace().isEmpty()) 
{//if there is space available
      int index=(int)(Math.random()*list.size())%list.size();//choosing a random empty space
      Tile emptyTime=list.get(index);//getting the chosen empty tile
      emptyTime.value=Math.random() < 0.9 ? 2 : 4;//assigning tile a value of 2 or 4
    }
  }

  private List<Tile> availableSpace() 
{//getting a list of all empty tiles on the board
    final List<Tile> list=new ArrayList<Tile>(16);
    for (Tile t : myTiles) 
{//if the tile is empty, add it to the list
      if (t.isEmpty()) 
{
        list.add(t);
      }
    }
    return list;
  }
// chacking if the board is full (no empty spaces left)
  private boolean isFull() 
{
    return availableSpace().size()==0;//if there are no available spaces,its full
  }

//checking if the player can make a move (i.e., if tiles can be merged or moved)
  boolean canMove() 
{
    if (!isFull())//if there is at least one empty tile, the player can move
{
      return true;
    }//checking for possible moves by comparing adjacent tiles
    for (int x=0;x<4;x++) 
{
      for (int y=0;y<4;y++) 
{
        Tile t=tileAt(x,y);
        if ((x<3 && t.value==tileAt(x+1,y).value) || ((y<3) && t.value==tileAt(x,y+1).value)) 
{
          return true;// If two adjacent tiles have the same value, a move is possible
        }
      }
    }
    return false;//no moves are possible
  }

  private boolean compare(Tile[] line1, Tile[] line2) 
{//to compare 2 lines of tiles for detecting changes
    if (line1==line2) 
{
      return true;
    } 
else if (line1.length != line2.length) 
{
      return false;//if any tiles in the lines are different 
    }

    for (int i=0;i<line1.length;i++) 
{
      if (line1[i].value != line2[i].value) 
{
        return false;
      }
    }
    return true;
  }
//rotating the board by a specified angle(90,180,270 degrees)
  private Tile[] rotate(int angle) 
{
    Tile[] newTiles=new Tile[4*4];
    int offsetX=3,offsetY=3;
    if(angle==90) 
{
      offsetY=0;
    } 
else if(angle==270) 
{
      offsetX=0;
    }

    double rad=Math.toRadians(angle);
    int cos=(int)Math.cos(rad);
    int sin=(int)Math.sin(rad);
    for (int x=0;x<4;x++) 
{
      for (int y=0;y<4;y++)
{
        int newX=(x*cos)-(y*sin)+offsetX;
        int newY=(x*sin)+(y*cos)+offsetY;
        newTiles[(newX)+(newY) *4]=tileAt(x,y);//rotating and placing tiles in new positions
      }
    }
    return newTiles;
  }
//moving a line of tiles to one side
  private Tile[] moveLine(Tile[] oldLine) 
{
    LinkedList<Tile> l =new LinkedList<Tile>();//linked list to hold empty tiles
    for(int i=0;i<4;i++) 
{//iterating through oldline
      if(!oldLine[i].isEmpty())//tile empty or not
        l.addLast(oldLine[i]);//adding non-empty tile to linked list
    }
    if (l.size() ==0)//if linked  list is empty,return original line
{
      return oldLine;
    } 
else 
{
      Tile[] newLine=new Tile[4];//new array for moved tiles
      ensureSize(l,4);//ensuring linked list has 4 tiles
      for (int i=0;i<4;i++) //tiles from linked list to new array
{
        newLine[i]=l.removeFirst();
      }
      return newLine;//return new line with moved tiles
    }
  }
//merging line of tiles by combining identical adjacent tiles
  private Tile[] mergeLine(Tile[] oldLine) 
{
    LinkedList<Tile> list=new LinkedList<Tile>();//to store merged tiles
    for (int i=0;i<4 && !oldLine[i].isEmpty();i++) 
{
      int num=oldLine[i].value;//current tile value
      if (i<3 && oldLine[i].value==oldLine[i+1].value)//if current tile equals next one
{
        num *=2;
        s+=num;
        int t=2048;//target
        if(num==t) 
{
          w=true;
        }
        i++;
      }
      list.add(new Tile(num));//adding merged or original tile to list
    }
    if (list.size() ==0) 
{//if no tile matched return original line
      return oldLine;
    } 
else 
{
      ensureSize(list,4);//ensuring list has 4 tiles
      return list.toArray(new Tile[4]);//linked list to array and return it
    }
  }
//ensuring the linked list has a specified size, adding empty tiles if necessary
  private static void ensureSize(java.util.List<Tile> l, int s) 
{
    while(l.size() !=s)//list size not equal to specified size
{
      l.add(new Tile());//then add empty tile
    }
  }
//line of tiles at index specified
  private Tile[] getLine(int index) 
{
    Tile[] result=new Tile[4];//hold tiles
    for (int i=0;i<4;i++) 
{
      result[i]=tileAt(i,index);//get tile at position(i,index)
    }
    return result;
  }
//setting line of tiles at specified 
  private void setLine(int index,Tile[] re) 
{
    System.arraycopy(re,0,myTiles,index*4,4);//copying new line to tiles array
  }
//display tiles and score
  @Override
  public void paint(Graphics g) 
{
    super.paint(g);//calling paint method superclass
    g.setColor(bg);//background colour
    g.fillRect(0,0,this.getSize().width,this.getSize().height);//complete background colouring
    for (int y=0;y<4;y++) 
{
      for(int x=0;x<4;x++) 
{
        drawTile(g,myTiles[x+ y*4],x,y);//each tile on grid
      }
    }
  }
//drawing a tile at the specified position with its value
  private void drawTile(Graphics g2, Tile tile, int x, int y) 
{
    Graphics2D g=((Graphics2D) g2);
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_NORMALIZE);
    int value=tile.value;
    int xOffset=offsetCoors(x);//x coordinate
    int yOffset=offsetCoors(y);//y coordinate
    g.setColor(tile.getBackground());
    g.fillRoundRect(xOffset,yOffset,ts,ts,14,14);//rounded corner tiles
    g.setColor(tile.getForeground());
    final int size=value < 100 ? 36 : value < 1000 ? 32 : 24;//adjusting font size based on tile value
    final Font font=new Font(fn,Font.BOLD,size);
    g.setFont(font);
//tile value to string
    String si=String.valueOf(value);
    final FontMetrics fm=getFontMetrics(font);

    final int wi=fm.stringWidth(si);//width of string
    final int h=-(int) fm.getLineMetrics(si,g).getBaselineOffsets()[2];

    if (value != 0)
      g.drawString(si,xOffset+(ts-wi)/2,yOffset+ts-(ts-h)/2 -2);

    if (w || l) 
{//if game lost or won
      g.setColor(new Color(255,255,255,30));
      g.fillRect(0,0,getWidth(),getHeight());
      g.setColor(new Color(78,139,202));
      g.setFont(new Font(fn,Font.BOLD,48));
      if(w) 
{
        g.drawString("You won!",68,150);
      }
      if(l) 
{
        g.drawString("Game over!",40,130);
        g.drawString("You lose!",54,180);
      }
      if(w || l) 
{
        g.setFont(new Font(fn,Font.PLAIN,16));
        g.setColor(new Color(128,128,128,128));
        g.drawString("Press ENTER to play again",80,getHeight()-40);
      }
    }
    g.setFont(new Font(fn,Font.PLAIN,18));
    g.drawString("Score: "+s,120,330);

  }
//calculating the x or y coordinate for a tile based on its position in the grid
  private static int offsetCoors(int arg) 
{
    return arg *(tm+ts)+tm;
  }

  static class Tile 
{
    int value;

    public Tile() 
{
      this(0);
    }

    public Tile(int num) 
{
      value=num;
    }

    public boolean isEmpty() 
{
      return value==0;
    }

    public Color getForeground() 
{
      return value < 16 ? new Color(0x776e65) :  new Color(0xf9f6f2);
    }

    public Color getBackground() 
{
      switch (value) {
        case 2:    return new Color(0xeee4da);
        case 4:    return new Color(0xede0c8);
        case 8:    return new Color(0xf2b179);
        case 16:   return new Color(0xf59563);
        case 32:   return new Color(0xf67c5f);
        case 64:   return new Color(0xf65e3b);
        case 128:  return new Color(0xedcf72);
        case 256:  return new Color(0xedcc61);
        case 512:  return new Color(0xedc850);
        case 1024: return new Color(0xedc53f);
        case 2048: return new Color(0xedc22e);
      }
      return new Color(0xcdc1b4);
    }
  }

  public static void main(String[] args) 
{
    JFrame game = new JFrame();
    game.setTitle("2048 Game");
    game.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    game.setSize(340, 400);
    game.setResizable(false);
    game.add(new Game2048());
    game.setLocationRelativeTo(null);
    game.setVisible(true);
  }
}