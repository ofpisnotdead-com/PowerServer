# frozen_string_literal: true

require 'helper'

class HeartbeatTest < Minitest::Test
  include MasterHelpers

  def teardown
    @servers&.each(&:close)
  end

  def server(...)
    (@servers ||= []) << FakeServer.new(...)
    @servers.last
  end

  def test_a_heartbeat_is_answered_with_a_status_query
    game = server(2303)
    game.heartbeat(MASTER, statechanged: 1)
    data, from, from_port = game.next_query
    assert_equal '\\status\\', data
    assert_equal MASTER, from
    assert_equal 27_900, from_port
  end

  def test_an_answering_server_is_listed_with_its_query_port
    game = server(2313)
    game.heartbeat(MASTER, statechanged: 1)
    assert wait_until { listed_servers(MASTER).include?("#{SELF}:2313") }
  end

  def test_servers_txt_lists_the_game_port
    game = server(2323)
    game.heartbeat(MASTER, statechanged: 1)
    assert wait_until { servers_txt('master').include?("#{SELF}:2322") }
  end

  def test_a_server_that_does_not_answer_is_not_listed
    game = server(2333, answer: false)
    game.heartbeat(MASTER, statechanged: 1)
    refute_nil game.next_query
    sleep 2
    refute_includes listed_servers(MASTER), "#{SELF}:2333"
  end

  def test_a_repeated_heartbeat_without_state_change_is_not_queried_again
    game = server(2343)
    game.heartbeat(MASTER, statechanged: 1)
    refute_nil game.next_query
    sleep 0.5
    game.heartbeat(MASTER)
    assert_nil game.next_query(2)
  end

  def test_a_state_change_is_queried_again
    game = server(2353)
    game.heartbeat(MASTER, statechanged: 1)
    refute_nil game.next_query
    sleep 0.5
    game.heartbeat(MASTER, statechanged: 1)
    refute_nil game.next_query
  end

  def test_an_unknown_game_is_ignored
    game = server(2363)
    game.heartbeat(MASTER, statechanged: 1, game: 'notagame')
    assert_nil game.next_query(2)
  end

  def test_a_heartbeat_with_a_port_below_1024_is_ignored
    game = server(2373)
    game.send(MASTER, '\\heartbeat\\80\\gamename\\opflashr\\statechanged\\1')
    assert_nil game.next_query(2)
  end
end
