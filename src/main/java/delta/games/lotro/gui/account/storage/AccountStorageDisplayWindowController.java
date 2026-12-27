package delta.games.lotro.gui.account.storage;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

import delta.common.ui.swing.GuiFactory;
import delta.common.ui.swing.windows.WindowController;
import delta.games.lotro.account.Account;
import delta.games.lotro.account.AccountOnServer;
import delta.games.lotro.account.AccountUtils;
import delta.games.lotro.account.events.AccountEvent;
import delta.games.lotro.account.events.AccountEventType;
import delta.games.lotro.character.CharacterFile;
import delta.games.lotro.character.events.CharacterEvent;
import delta.games.lotro.character.events.CharacterEventType;
import delta.games.lotro.character.storage.AccountServerStorage;
import delta.games.lotro.character.storage.CharacterStorage;
import delta.games.lotro.character.storage.StorageUtils;
import delta.games.lotro.character.storage.StoragesIO;
import delta.games.lotro.character.storage.vaults.Vault;
import delta.games.lotro.character.storage.vaults.io.VaultsIo;
import delta.games.lotro.character.storage.wallet.Wallet;
import delta.games.lotro.character.storage.wallet.io.xml.WalletsIO;
import delta.games.lotro.gui.character.storage.StorageDisplayPanelController;
import delta.games.lotro.gui.character.storage.StorageFilterController;
import delta.games.lotro.gui.character.storage.own.StorageButtonsPanelController;
import delta.games.lotro.gui.common.storage.AbstractStorageDisplayWindowController;
import delta.games.lotro.gui.utils.l10n.Labels;
import delta.games.lotro.utils.events.EventsManager;
import delta.games.lotro.utils.events.GenericEventsListener;

/**
 * Controller for an "account/server storage" window.
 * @author DAM
 */
public class AccountStorageDisplayWindowController extends AbstractStorageDisplayWindowController
{
  /**
   * Window identifier.
   */
  public static final String IDENTIFIER="ACCOUNT_STORAGE";

  // Data
  private AccountOnServer _accountOnServer;
  private List<CharacterFile> _characters;
  // Controllers
  private AccountStorageSummaryPanelController _summaryController;
  // Listeners
  private GenericEventsListener<AccountEvent> _accountEventsListener;

  /**
   * Constructor.
   * @param parent Parent controller.
   * @param accountOnServer Account/server to use.
   */
  public AccountStorageDisplayWindowController(WindowController parent, AccountOnServer accountOnServer)
  {
    super(parent);
    _accountOnServer=accountOnServer;
    _characters=AccountUtils.getCharacters(accountOnServer);
    _accountEventsListener=new GenericEventsListener<AccountEvent>()
    {
      @Override
      public void eventOccurred(AccountEvent event)
      {
        AccountEventType type=event.getType();
        if (type==AccountEventType.STORAGE_UPDATED)
        {
          if (event.getAccount()==_accountOnServer.getAccount())
          {
            updateContents();
          }
        }
      }
    };
    EventsManager.addListener(AccountEvent.class,_accountEventsListener);
    updateContents();
  }

  @Override
  protected JComponent buildContents()
  {
    JPanel panel=GuiFactory.buildPanel(new GridBagLayout());
    // Summary
    _summaryController=new AccountStorageSummaryPanelController();
    // Display
    _panelController=new StorageDisplayPanelController(this,_filter);
    // Table
    JPanel tablePanel=_panelController.getPanel();
    // Buttons
    _buttonsController=new StorageButtonsPanelController(this,_filter,_items);
    // Filter
    _filterController=new StorageFilterController(_filter,this);
    JPanel filterPanel=_filterController.getPanel();
    TitledBorder filterBorder=GuiFactory.buildTitledBorder(Labels.getLabel("shared.title.filter"));
    filterPanel.setBorder(filterBorder);
    // Whole panel
    GridBagConstraints c=new GridBagConstraints(0,0,1,1,0,0,GridBagConstraints.NORTHWEST,GridBagConstraints.NONE,new Insets(0,0,0,0),0,0);
    panel.add(_summaryController.getPanel(),c);
    // Buttons panel
    JPanel buttonsPanel=_buttonsController.getPanel();
    // - filter+buttons panel
    JPanel filterAndButtonsPanel=GuiFactory.buildPanel(new GridBagLayout());
    {
      c=new GridBagConstraints(0,0,1,1,1.0,0,GridBagConstraints.WEST,GridBagConstraints.HORIZONTAL,new Insets(0,0,0,0),0,0);
      filterAndButtonsPanel.add(filterPanel,c);
      c=new GridBagConstraints(1,0,1,1,0,0,GridBagConstraints.WEST,GridBagConstraints.NONE,new Insets(0,5,0,5),0,0);
      filterAndButtonsPanel.add(buttonsPanel,c);
    }
    c=new GridBagConstraints(0,1,2,1,1,0,GridBagConstraints.WEST,GridBagConstraints.HORIZONTAL,new Insets(0,0,0,0),0,0);
    panel.add(filterAndButtonsPanel,c);
    c=new GridBagConstraints(0,2,2,1,1,1,GridBagConstraints.WEST,GridBagConstraints.BOTH,new Insets(0,0,0,0),0,0);
    panel.add(tablePanel,c);
    return panel;
  }

  @Override
  protected JDialog build()
  {
    JDialog dialog=super.build();
    dialog.setMinimumSize(new Dimension(950,350));
    dialog.setSize(950,700);
    dialog.setResizable(true);
    return dialog;
  }

  @Override
  public String getWindowIdentifier()
  {
    return IDENTIFIER;
  }

  /**
   * Handle character events.
   * @param event Source event.
   */
  @Override
  public void eventOccurred(CharacterEvent event)
  {
    CharacterEventType type=event.getType();
    if (type==CharacterEventType.CHARACTER_STORAGE_UPDATED)
    {
      CharacterFile toon=event.getToonFile();
      if (_characters.contains(toon))
      {
        updateContents();
      }
    }
  }

  /**
   * Update contents.
   */
  private void updateContents()
  {
    // Title
    Account account=_accountOnServer.getAccount();
    String accountName=account.getAccountName();
    String serverName=_accountOnServer.getServerName();
    String title=Labels.getLabel("account.storage.window.title",new Object[] {accountName,serverName});
    getDialog().setTitle(title);
    // Update storage
    AccountServerStorage storage=new AccountServerStorage(accountName,serverName);
    Vault sharedVault=VaultsIo.load(account,serverName);
    storage.setSharedVault(sharedVault);
    Wallet sharedWallet=WalletsIO.loadAccountSharedWallet(account,serverName);
    storage.setSharedWallet(sharedWallet);
    for(CharacterFile character : _characters)
    {
      CharacterStorage characterStorage=StoragesIO.loadCharacterStorage(character);
      storage.addStorage(character.getName(),characterStorage);
    }
    _summaryController.update(storage);
    AccountOnServer accountOnServer=account.getServer(serverName);
    _items=StorageUtils.buildAccountItems(accountOnServer);
    _panelController.update(_items);
    _buttonsController.update(_items);
    _filterController.update(_items);
  }

  /**
   * Release all managed resources.
   */
  @Override
  public void dispose()
  {
    super.dispose();
    // Listeners
    EventsManager.removeListener(AccountEvent.class,_accountEventsListener);
    _accountEventsListener=null;
    // Data
    _accountOnServer=null;
    _characters=null;
    // Controllers
    if (_summaryController!=null)
    {
      _summaryController.dispose();
      _summaryController=null;
    }
  }
}
